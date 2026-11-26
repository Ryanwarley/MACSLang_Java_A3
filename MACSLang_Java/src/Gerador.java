import java.util.*; // Importa conjuntos e mapas.

class Gerador {
    String tipo(String t) { return Map.of("int","int","float","double","char","char","bool","boolean","string","String").get(t); } // Equivalentes Java.
    String id(String nome) { return "m_"+nome; } // Evita colisão com palavras reservadas Java.
    String expr(Sintatico.No n) {
        var f=n.filhos; // Filhos da expressão.
        return switch(n.classe) {
            case "literal" -> n.texto; // Preserva o literal.
            case "nome" -> id(n.texto); // Nome da variável.
            case "call" -> id(n.texto)+"("+String.join(", ",f.stream().map(this::expr).toList())+")"; // Chamada e argumentos.
            case "un" -> "("+n.texto+expr(f.get(0))+")"; // Operação unária.
            case "bin" -> {
                String a=expr(f.get(0)), b=expr(f.get(1)); // Traduz operandos.
                if(f.get(0).tipo.equals("string") && Set.of("==","!=").contains(n.texto)) yield "("+(n.texto.equals("!=")?"!":"")+"Objects.equals("+a+", "+b+"))"; // Igualdade textual por conteúdo.
                yield "("+a+" "+n.texto+" "+b+")"; // Operação comum.
            }
            default -> throw new IllegalArgumentException("Expressão desconhecida"); // Nó inválido.
        };
    }
    String simples(Sintatico.No n) {
        if(n.classe.equals("var")) return tipo(n.tipo)+" "+id(n.texto)+" = "+(n.filhos.isEmpty()?Map.of("int","0","float","0.0","char","'\\0'","bool","false","string","\"\"").get(n.tipo):expr(n.filhos.get(0))); // Declaração inicializada.
        return id(n.texto)+" = "+expr(n.filhos.get(0)); // Atribuição.
    }
    String comando(Sintatico.No n) {
        var f=n.filhos; // Filhos do comando.
        return switch(n.classe) {
            case "var","atrib" -> simples(n)+";\n"; // Finaliza instrução simples.
            case "print" -> "System.out.println("+expr(f.get(0))+");\n"; // Saída no console.
            case "input" -> id(n.texto)+" = leitor."+Map.of("int","nextInt()","float","nextDouble()","char","next().charAt(0)","bool","nextBoolean()","string","next()").get(n.tipo)+";\n"; // Entrada tipada.
            case "return" -> "return "+expr(f.get(0))+";\n"; // Retorno.
            case "bloco" -> "{\n"+String.join("",f.stream().map(this::comando).toList())+"}\n"; // Agrupa instruções.
            case "if" -> "if ("+expr(f.get(0))+") "+comando(f.get(1))+(f.size()==3?"else "+comando(f.get(2)):""); // Condicional.
            case "while" -> "while ("+expr(f.get(0))+") "+comando(f.get(1)); // Laço while.
            case "for" -> "for ("+simples(f.get(0))+"; "+expr(f.get(1))+"; "+simples(f.get(2))+") "+comando(f.get(3)); // Laço for.
            case "func" -> {
                List<String> params=new ArrayList<>(); // Lista de parâmetros traduzidos.
                for(int i=0;i<f.size()-1;i++) params.add(tipo(f.get(i).tipo)+" "+id(f.get(i).texto)); // Traduz parâmetros.
                yield "static "+tipo(n.tipo)+" "+id(n.texto)+"("+String.join(", ",params)+") "+comando(f.get(f.size()-1)); // Gera método estático.
            }
            default -> throw new IllegalArgumentException("Comando desconhecido"); // Nó inesperado.
        };
    }
    String gerar(Sintatico.No raiz) {
        StringBuilder codigo=new StringBuilder("import java.util.*;\nclass Programa {\nstatic Scanner leitor = new Scanner(System.in);\n"); // Cabeçalho do programa.
        for(var n:raiz.filhos) if(n.classe.equals("func")) codigo.append(comando(n)); // Funções ficam fora do main.
        codigo.append("public static void main(String[] args) {\n"); // Abre método principal.
        for(var n:raiz.filhos) if(!n.classe.equals("func")) codigo.append(comando(n)); // Traduz comandos principais.
        return codigo.append("}\n}\n").toString(); // Fecha e entrega o código Java.
    }
}
