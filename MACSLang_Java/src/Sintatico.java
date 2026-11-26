import java.util.*; // Importa as listas usadas na árvore.

class Sintatico {
    // Cada nó guarda uma instrução, expressão ou declaração.
    static class No {
        String classe, texto, tipo;
        List<No> filhos = new ArrayList<>(); // Partes internas do nó.
        No(String classe, String texto, String tipo, No... filhos) {
            this.classe = classe; // Categoria do nó.
            this.texto = texto; // Nome, valor ou operador.
            this.tipo = tipo; // Tipo de dado, quando conhecido.
            this.filhos.addAll(Arrays.asList(filhos)); // Adiciona os filhos recebidos.
        }
    }
    final List<Lexico.Token> tokens; // Lista produzida pelo léxico.
    int posicao = 0; // Índice do token atual.
    Sintatico(List<Lexico.Token> tokens) { this.tokens = tokens; } // Recebe os tokens.
    Lexico.Token atual() { return tokens.get(posicao); } // Consulta o token atual.
    boolean eh(String texto) { return atual().texto().equals(texto) && !Set.of("string","char").contains(atual().tipo()); } // Compara símbolos e palavras.
    boolean aceitar(String texto) { if (!eh(texto)) return false; posicao++; return true; } // Avança se houver correspondência.
    void erro(String mensagem) { throw new IllegalArgumentException("Linha " + atual().linha() + ": " + mensagem + "; encontrado " + atual().texto()); } // Informa erro.
    void exigir(String texto) { if (!aceitar(texto)) erro("Esperado " + texto); } // Exige um símbolo.
    String nome() { if (!atual().tipo().equals("nome")) erro("Esperado nome"); return tokens.get(posicao++).texto(); } // Lê identificador.
    String tipo() { String t = atual().texto(); if (!Set.of("int","float","char","bool","string").contains(t)) erro("Tipo inválido"); posicao++; return t; } // Lê tipo válido.
    No analisar() {
        No raiz = new No("programa","",""); // Raiz da árvore.
        while (!eh("<fim>")) raiz.filhos.add(comando()); // Lê todas as instruções.
        return raiz; // Entrega a árvore.
    }
    No bloco() {
        exigir("{"); // Abre o bloco.
        No n = new No("bloco","",""); // Agrupa comandos.
        while (!eh("}")) n.filhos.add(comando()); // Lê até a chave final.
        exigir("}"); // Fecha o bloco.
        return n;
    }
    No declaracao() {
        String id = nome(); // Nome da variável.
        exigir(":"); // Separador obrigatório.
        No n = new No("var",id,tipo()); // Tipo declarado.
        if (aceitar("=")) n.filhos.add(expressao(1)); // Inicialização opcional.
        return n;
    }
    No atribuicao() { String id = nome(); exigir("="); return new No("atrib",id,"",expressao(1)); } // Lê uma atribuição.
    No comando() {
        if (aceitar("var")) { No n = declaracao(); exigir(";"); return n; } // Declaração.
        if (aceitar("print")) { exigir("("); No n = new No("print","","",expressao(1)); exigir(")"); exigir(";"); return n; } // Saída.
        if (aceitar("input")) { exigir("("); No n = new No("input",nome(),""); exigir(")"); exigir(";"); return n; } // Entrada.
        if (aceitar("if")) { exigir("("); No n = new No("if","","",expressao(1)); exigir(")"); n.filhos.add(bloco()); if (aceitar("else")) n.filhos.add(bloco()); return n; } // Condicional.
        if (aceitar("while")) { exigir("("); No c = expressao(1); exigir(")"); return new No("while","","",c,bloco()); } // Repetição.
        if (aceitar("for")) { exigir("("); No i = aceitar("var") ? declaracao() : atribuicao(); exigir(";"); No c = expressao(1); exigir(";"); No a = atribuicao(); exigir(")"); return new No("for","","",i,c,a,bloco()); } // Laço com três partes.
        if (aceitar("func")) {
            No n = new No("func",nome(),""); // Nome da função.
            exigir("("); // Abre parâmetros.
            if (!eh(")")) do { String id = nome(); exigir(":"); n.filhos.add(new No("param",id,tipo())); } while (aceitar(",")); // Lê parâmetros.
            exigir(")"); exigir(":"); n.tipo = tipo(); // Tipo de retorno.
            n.filhos.add(bloco()); // Corpo da função.
            return n;
        }
        if (aceitar("return")) { No n = new No("return","","",expressao(1)); exigir(";"); return n; } // Retorno.
        No n = atribuicao(); // Caso restante: atribuição.
        exigir(";"); // Final obrigatório.
        return n;
    }
    int prioridade(String op) {
        return switch (op) { // Operadores mais fortes têm números maiores.
            case "||" -> 1; case "&&" -> 2; case "==","!=" -> 3;
            case "<",">","<=",">=" -> 4; case "+","-" -> 5;
            case "*","/","%" -> 6; default -> 0;
        };
    }
    No expressao(int minimo) {
        No esquerda = valor(); // Primeiro operando.
        while (atual().tipo().equals("simbolo") && prioridade(atual().texto()) >= minimo) {
            String op = tokens.get(posicao++).texto(); // Operador encontrado.
            No direita = expressao(prioridade(op)+1); // Resolve operadores mais fortes.
            esquerda = new No("bin",op,"",esquerda,direita); // Une os operandos.
        }
        return esquerda;
    }
    No valor() {
        if (aceitar("(")) { No n = expressao(1); exigir(")"); return n; } // Expressão agrupada.
        if (eh("-") || eh("+") || eh("!")) return new No("un",tokens.get(posicao++).texto(),"",valor()); // Operador unário.
        Lexico.Token t = atual(); // Consulta o próximo elemento.
        if (Set.of("int","float","char","string").contains(t.tipo()) || eh("true") || eh("false")) {
            posicao++; // Consome o literal.
            return new No("literal",t.texto(),t.tipo().equals("reservada") ? "bool" : t.tipo()); // Registra valor e tipo.
        }
        String id = nome(); // Lê um identificador.
        if (!aceitar("(")) return new No("nome",id,""); // Variável simples.
        No n = new No("call",id,""); // Chamada de função.
        if (!eh(")")) do { n.filhos.add(expressao(1)); } while (aceitar(",")); // Argumentos.
        exigir(")"); // Fecha a chamada.
        return n;
    }
}
