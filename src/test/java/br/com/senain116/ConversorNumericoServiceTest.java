package br.com.senain116;

import br.com.senain116.service.ConversorNumericoService;
import br.com.senain116.stubclasses.NumberConversionSoapType;
import jakarta.jws.WebService;
import jakarta.xml.ws.Endpoint;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.net.ServerSocket;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Sobe um NumberConversion de mentira em localhost e aponta o cliente para ele.
 * Assim da para validar o caminho SOAP inteiro (serializacao, wrappers,
 * namespaces, chamada e resposta) sem depender do dataaccess.com.
 */
class ConversorNumericoServiceTest {

    /** Implementacao falsa da mesma interface publicada pelo servico real. */
    @WebService(
            endpointInterface = "br.com.senain116.stubclasses.NumberConversionSoapType",
            targetNamespace = "http://www.dataaccess.com/webservicesserver/",
            serviceName = "NumberConversion",
            portName = "NumberConversionSoap")
    public static class NumberConversionFake implements NumberConversionSoapType {

        @Override
        public String numberToWords(BigInteger ubiNum) {
            // Resposta com espaco no fim, igual ao servico de verdade.
            return switch (ubiNum.toString()) {
                case "0" -> "zero ";
                case "7" -> "seven ";
                case "1234" -> "one thousand two hundred and thirty four ";
                default -> "numero " + ubiNum + " ";
            };
        }

        @Override
        public String numberToDollars(BigDecimal dNum) {
            if (dNum.compareTo(new BigDecimal("1234.56")) == 0) {
                return "one thousand two hundred and thirty four dollars and fifty six cents ";
            }
            return "valor " + dNum.toPlainString() + " ";
        }
    }

    private static Endpoint endpoint;
    private static ConversorNumericoService conversor;

    @BeforeAll
    static void publicar() throws IOException {
        int porta;
        try (ServerSocket socket = new ServerSocket(0)) {
            porta = socket.getLocalPort();
        }
        String endereco = "http://localhost:" + porta + "/NumberConversion.wso";
        endpoint = Endpoint.publish(endereco, new NumberConversionFake());
        conversor = new ConversorNumericoService(endereco);
    }

    @AfterAll
    static void parar() {
        if (endpoint != null) {
            endpoint.stop();
        }
    }

    @Test
    void converteNumeroPorExtenso() {
        assertEquals(
                "one thousand two hundred and thirty four",
                conversor.porExtenso(BigInteger.valueOf(1234))
        );
        assertEquals("seven", conversor.porExtenso(BigInteger.valueOf(7)));
    }

    @Test
    void converteZero() {
        assertEquals("zero", conversor.porExtenso(BigInteger.ZERO));
    }

    @Test
    void converteValorEmDolares() {
        assertEquals(
                "one thousand two hundred and thirty four dollars and fifty six cents",
                conversor.emDolares(new BigDecimal("1234.56"))
        );
    }

    @Test
    void removeOEspacoSobrandoDaResposta() {
        String resposta = conversor.porExtenso(BigInteger.valueOf(7));
        assertTrue(resposta.equals(resposta.trim()), "resposta veio com espaco sobrando");
    }

    @Test
    void rejeitaNumeroNegativoSemChamarOServico() {
        IllegalArgumentException erro = assertThrows(
                IllegalArgumentException.class,
                () -> conversor.porExtenso(BigInteger.valueOf(-1))
        );
        assertTrue(erro.getMessage().contains("positivos"));

        assertThrows(
                IllegalArgumentException.class,
                () -> conversor.emDolares(new BigDecimal("-0.01"))
        );
    }

    @Test
    void rejeitaEntradaNula() {
        assertThrows(IllegalArgumentException.class, () -> conversor.porExtenso(null));
        assertThrows(IllegalArgumentException.class, () -> conversor.emDolares(null));
    }
}
