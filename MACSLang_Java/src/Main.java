import java.nio.file.*; // Permite ler e gravar arquivos.
import javax.tools.ToolProvider; // Dá acesso ao compilador Java do JDK.

public class Main {
    public static void main(String[] args) {
        String fase="Leitura"; // Identifica a etapa atual.
        try {
            if(args.length!=1) throw new IllegalArgumentException("Use: java -cp out Main exemplos/fatorial.macs"); // Exige um arquivo.
            Files.createDirectories(Path.of("out")); // Cria a pasta de saída.
            Files.deleteIfExists(Path.of("out/Programa.class")); // Remove bytecode antigo.
            Files.deleteIfExists(Path.of("out/Programa.java")); // Remove tradução antiga.
            String codigo=Files.readString(Path.of(args[0])); // Lê código MACSLang.
            fase="Léxico"; // Primeira etapa.
            var tokens=Lexico.analisar(codigo); // Reconhece tokens.
            System.out.println("[OK] Análise léxica"); // Confirma sucesso.
            fase="Sintático"; // Segunda etapa.
            var arvore=new Sintatico(tokens).analisar(); // Monta árvore.
            System.out.println("[OK] Análise sintática"); // Confirma sucesso.
            fase="Semântico"; // Terceira etapa.
            new Semantico().analisar(arvore); // Confere tipos e nomes.
            System.out.println("[OK] Análise semântica"); // Confirma sucesso.
            fase="Geração"; // Quarta etapa.
            Files.writeString(Path.of("out/Programa.java"),new Gerador().gerar(arvore)); // Escreve Java traduzido.
            var compilador=ToolProvider.getSystemJavaCompiler(); // Obtém javac.
            if(compilador==null) throw new IllegalStateException("Instale o JDK, não apenas o JRE"); // Verifica disponibilidade.
            int resultado=compilador.run(null,null,null,"-encoding","UTF-8","-d","out","out/Programa.java"); // Gera bytecode.
            if(resultado!=0) throw new IllegalStateException("Falha ao compilar código Java gerado"); // Verifica compilação.
            System.out.println("[OK] Geração de código: out/Programa.java e out/Programa.class"); // Mostra arquivos gerados.
        } catch(Exception e) {
            System.err.println("[ERRO - "+fase+"] "+e.getMessage()); // Informa causa e etapa.
            System.exit(1); // Indica falha ao terminal.
        }
    }
}
