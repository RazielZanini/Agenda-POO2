# Meus Compromissos (Trabalho POO2)

## Como rodar
1. Execute o script `banco.sql` no MySQL.
2. Ajuste usuário e senha em `src/agenda/Conexao.java`.
3. Baixe o MySQL Connector/J (arquivo .jar) e coloque em `lib/`.
4. No NetBeans/IntelliJ/Eclipse, adicione o .jar às bibliotecas e execute `agenda.Main`.

Pelo terminal (JDK 17 ou superior):

    javac -encoding UTF-8 -d out src/agenda/*.java
    java -cp "out:lib/*" agenda.Main        (no Windows use ; no lugar de :)

O log é gravado em `agenda.log`, na pasta de onde o programa foi executado.
