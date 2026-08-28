package br.com.senain116.service;

import br.com.senain116.stubclasses.NumberConversionSoapType;
import jakarta.xml.ws.BindingProvider;
import jakarta.xml.ws.Service;

import javax.xml.namespace.QName;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.net.URL;

/**
 * Cliente do web service NumberConversion (dataaccess.com).
 *
 * O WSDL e lido de uma copia local no classpath (resources/wsdl), entao a
 * aplicacao nao baixa nada da internet para subir -- so na hora de fazer a
 * chamada de verdade. O endereco do endpoint pode ser trocado pelo construtor.
 */
public class ConversorNumericoService {

    public static final String ENDPOINT_PADRAO =
            "https://www.dataaccess.com/webservicesserver/NumberConversion.wso";

    private static final String NS = "http://www.dataaccess.com/webservicesserver/";
    private static final QName SERVICO = new QName(NS, "NumberConversion");
    private static final String WSDL_LOCAL = "/wsdl/NumberConversion.wsdl";

    private final NumberConversionSoapType porta;

    public ConversorNumericoService() {
        this(ENDPOINT_PADRAO);
    }

    /** Permite apontar para outro endpoint (usado nos testes). */
    public ConversorNumericoService(String endpoint) {
        URL wsdl = ConversorNumericoService.class.getResource(WSDL_LOCAL);
        if (wsdl == null) {
            throw new IllegalStateException(
                    "WSDL local nao encontrado no classpath: " + WSDL_LOCAL
            );
        }
        Service service = Service.create(wsdl, SERVICO);
        this.porta = service.getPort(NumberConversionSoapType.class);

        ((BindingProvider) porta).getRequestContext().put(
                BindingProvider.ENDPOINT_ADDRESS_PROPERTY,
                endpoint
        );
    }

    /** 1234 -> "one thousand two hundred and thirty four". */
    public String porExtenso(BigInteger numero) {
        if (numero == null) {
            throw new IllegalArgumentException("Informe um numero!");
        }
        if (numero.signum() < 0) {
            throw new IllegalArgumentException(
                    "O servico so converte numeros positivos (recebido: " + numero + ")!"
            );
        }
        return limpar(porta.numberToWords(numero));
    }

    /** 1234.56 -> "one thousand two hundred and thirty four dollars and fifty six cents". */
    public String emDolares(BigDecimal valor) {
        if (valor == null) {
            throw new IllegalArgumentException("Informe um valor!");
        }
        if (valor.signum() < 0) {
            throw new IllegalArgumentException(
                    "O servico so converte valores positivos (recebido: " + valor + ")!"
            );
        }
        return limpar(porta.numberToDollars(valor));
    }

    /** O servico devolve a frase com espaco sobrando no fim. */
    private static String limpar(String resposta) {
        return resposta == null ? "" : resposta.trim();
    }
}
