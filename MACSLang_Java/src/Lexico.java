import java.util.*; // Importa listas e conjuntos.
import java.util.regex.*; // Importa o reconhecimento de padrões.

class Lexico {
    record Token(String texto, String tipo, int linha) {} // Guarda cada elemento reconhecido.
    static final Set<String> RESERVADAS = Set.of("var","int","float","char","bool","string","print","input","if","else","while","for","func","return","true","false"); // Palavras da linguagem.
    static List<Token> analisar(String codigo) {
        List<Token> tokens = new ArrayList<>(); // Lista inicialmente vazia.
        Pattern padrao = Pattern.compile("\\s+|//[^\\n]*|\"(?:\\\\.|[^\"\\\\\\r\\n])*\"|'(?:\\\\.|[^'\\\\\\r\\n])'|[0-9]+(?:\\.[0-9]+)?|[a-zA-Z_][a-zA-Z_0-9]*|==|!=|<=|>=|&&|\\|\\||[+*/%<>=!;:,(){}-]"); // Padrões válidos.
        Matcher leitor = padrao.matcher(codigo); // Percorre o texto.
        int posicao = 0, linha = 1; // Localização inicial.
        while (posicao < codigo.length()) {
            leitor.region(posicao, codigo.length()); // Limita a busca ao trecho restante.
            if (!leitor.lookingAt()) throw new IllegalArgumentException("Linha " + linha + ": caractere inválido: " + codigo.charAt(posicao)); // Rejeita símbolos desconhecidos.
            String texto = leitor.group(); // Obtém o trecho reconhecido.
            String tipo = "simbolo"; // Categoria padrão.
            if (texto.startsWith("\"") ) tipo = "string"; // Literal textual.
            else if (texto.startsWith("'")) tipo = "char"; // Literal de caractere.
            else if (Character.isDigit(texto.charAt(0))) tipo = texto.contains(".") ? "float" : "int"; // Número.
            else if (RESERVADAS.contains(texto)) tipo = "reservada"; // Palavra especial.
            else if (Character.isLetter(texto.charAt(0)) || texto.startsWith("_")) tipo = "nome"; // Identificador.
            if (!texto.isBlank() && !texto.startsWith("//")) tokens.add(new Token(texto,tipo,linha)); // Ignora espaços e comentários.
            for (char c : texto.toCharArray()) if (c == '\n') linha++; // Conta linhas.
            posicao = leitor.end(); // Avança o cursor.
        }
        tokens.add(new Token("<fim>","fim",linha)); // Marca o fim do arquivo.
        return tokens; // Entrega a lista ao parser.
    }
}
