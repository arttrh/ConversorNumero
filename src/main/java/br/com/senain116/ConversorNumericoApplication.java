package br.com.senain116;

import br.com.senain116.stubclasses.NumberConversionSoapType;
import jakarta.xml.ws.Service;

import javax.xml.namespace.QName;
import java.math.BigInteger;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.Scanner;

public class ConversorNumericoApplication {
    public static void main (String[] args) throws MalformedURLException {
        Scanner sc = new Scanner(System.in);
   final String WSDL = "https://www.dataaccess.com/webservicesserver/NumberConversion.wso?WSDL";

   final String TARGET = "http://www.dataaccess.com/webservicesserver/";
   final String NAME = "NumberConversion";

   URL url = new URL(WSDL);
   QName qName = new QName (TARGET, NAME);
        Service service = Service.create(url, qName);

        NumberConversionSoapType conversor = service.getPort(NumberConversionSoapType.class);

        System.out.println("Prenchedor de CHEQUE!!");
        System.out.println("Digite o valor a ser preenchido");
        int valor = sc.nextInt();

        String convertido = conversor.numberToWords(BigInteger.valueOf(valor));
        System.out.println("Valor " + valor);
        System.out.println("Valor por extenso " + convertido);
    }
}
