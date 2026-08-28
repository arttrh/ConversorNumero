# Conversor Numerico (Preenchedor de Cheque)

Cliente SOAP em Java que consome o web service publico
[NumberConversion](https://www.dataaccess.com/webservicesserver/NumberConversion.wso?WSDL)
para escrever numeros por extenso -- o que se faz ao preencher um cheque.

## Requisitos

- Java 21
- Maven 3.9+

## Como rodar

```bash
mvn exec:java
```

Ou com o jar executavel:

```bash
mvn package
java -jar target/ConversorNumerico-1.0-SNAPSHOT.jar
```

## Uso

```
=== Preenchedor de CHEQUE ===

1) Numero por extenso   (ex.: 1234)
2) Valor em dolares     (ex.: 1234.56)
0) Sair
Opcao: 1
Valor: 1234
=> one thousand two hundred and thirty four
```

| Opcao | Operacao SOAP | Exemplo |
| --- | --- | --- |
| 1 | `NumberToWords` | `1234` -> `one thousand two hundred and thirty four` |
| 2 | `NumberToDollars` | `1234.56` -> `one thousand two hundred and thirty four dollars and fifty six cents` |

## Testes

```bash
mvn test
```

Os testes publicam um NumberConversion **falso** em `localhost` e apontam o
cliente para ele, entao validam o caminho SOAP inteiro (wrappers, namespaces,
serializacao e resposta) sem depender de internet.

## Notas de implementacao

**O WSDL fica no repositorio.** Uma copia esta em
`src/main/resources/wsdl/NumberConversion.wsdl` e o cliente le dali. Antes o
programa baixava o WSDL do dataaccess.com toda vez que subia, o que deixava a
inicializacao lenta e quebrava a aplicacao inteira se o site estivesse fora.
Agora a rede so e usada na chamada em si.

Para apontar para outro endpoint (util em teste ou atras de um mock):

```bash
java -Dconversor.endpoint=http://localhost:9999/NumberConversion.wso \
     -jar target/ConversorNumerico-1.0-SNAPSHOT.jar
```

**Regerando as stub classes.** As classes de `br.com.senain116.stubclasses`
estao versionadas e o build nao roda `wsimport`. Para regerar a partir do WSDL,
use o `jaxws-maven-plugin` (o `jaxws-rt` nao e um plugin Maven -- era esse o
motivo do build quebrar antes).

## Tratamento de erros

| Situacao | Resultado |
| --- | --- |
| Entrada nao numerica (`abc`) | `[erro] 'abc' nao e um numero valido.` |
| Numero negativo | Barrado antes de chamar o servico |
| Servico fora do ar | `[falha de conexao] ...`, sem stack trace |
