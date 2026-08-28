package br.com.senain116;

import br.com.senain116.service.ConversorNumericoService;
import jakarta.xml.ws.WebServiceException;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Scanner;

public class ConversorNumericoApplication {

    public static void main(String[] args) {
        // Permite apontar para outro endpoint: -Dconversor.endpoint=http://...
        String endpoint = System.getProperty(
                "conversor.endpoint",
                ConversorNumericoService.ENDPOINT_PADRAO
        );
        ConversorNumericoService conversor = new ConversorNumericoService(endpoint);
        Scanner sc = new Scanner(System.in);

        System.out.println("=== Preenchedor de CHEQUE ===");
        System.out.println("Converte numeros por extenso usando o web service NumberConversion.");

        while (true) {
            System.out.println("""

                    1) Numero por extenso   (ex.: 1234)
                    2) Valor em dolares     (ex.: 1234.56)
                    0) Sair""");
            System.out.print("Opcao: ");

            if (!sc.hasNextLine()) {
                break;
            }
            String opcao = sc.nextLine().trim();

            if (opcao.equals("0") || opcao.isEmpty() || opcao.equalsIgnoreCase("sair")) {
                break;
            }
            if (!opcao.equals("1") && !opcao.equals("2")) {
                System.out.println("[erro] Opcao invalida.");
                continue;
            }

            System.out.print("Valor: ");
            if (!sc.hasNextLine()) {
                break;
            }
            String entrada = sc.nextLine().trim();

            try {
                if (opcao.equals("1")) {
                    BigInteger numero = new BigInteger(entrada);
                    System.out.println("=> " + conversor.porExtenso(numero));
                } else {
                    BigDecimal valor = new BigDecimal(entrada.replace(",", "."));
                    System.out.println("=> " + conversor.emDolares(valor));
                }
            } catch (NumberFormatException e) {
                System.out.println("[erro] '" + entrada + "' nao e um numero valido.");
            } catch (IllegalArgumentException e) {
                System.out.println("[erro] " + e.getMessage());
            } catch (WebServiceException e) {
                System.out.println("[falha de conexao] Nao foi possivel falar com o web service: "
                        + e.getMessage());
            }
        }
        System.out.println("Ate mais!");
    }
}
