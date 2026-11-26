import java.util.*; // Importa mapas e pilhas de escopos.

class Semantico {
    final Deque<Map<String,String>> escopos = new ArrayDeque<>(); // Tabelas de variáveis por bloco.
    final Map<String,Sintatico.No> funcoes = new HashMap<>(); // Assinaturas das funções.
    String retorno = null; // Tipo de retorno da função atual.
    void erro(String msg) { throw new IllegalArgumentException(msg); } // Interrompe a análise.
    void abrir() { escopos.push(new HashMap<>()); } // Cria um escopo.
    void fechar() { escopos.pop(); } // Remove o escopo.
    void declarar(String nome,String tipo) {
        for (Map<String,String> tabela : escopos) if (tabela.containsKey(nome)) erro("Variável duplicada ou sombreamento não suportado: " + nome); // Evita repetição no bloco.
        escopos.peek().put(nome,tipo); // Registra o tipo.
    }
    String buscar(String nome) {
        for (Map<String,String> tabela : escopos) if (tabela.containsKey(nome)) return tabela.get(nome); // Procura do bloco interno para o externo.
        throw new IllegalArgumentException("Variável não declarada: " + nome); // Nome desconhecido.
    }
    boolean numero(String t) { return t.equals("int") || t.equals("float"); } // Identifica tipos numéricos.
    void compativel(String esperado,String recebido) {
        if (!esperado.equals(recebido) && !(esperado.equals("float") && recebido.equals("int"))) erro("Tipos incompatíveis: " + esperado + " e " + recebido); // Permite ampliação de int para float.
    }
    void analisar(Sintatico.No raiz) {
        for (var n : raiz.filhos) if (n.classe.equals("func") && funcoes.putIfAbsent(n.texto,n)!=null) erro("Função duplicada: " + n.texto); // Registra funções antecipadamente.
        for (var n : funcoes.values()) {
            abrir(); // Escopo independente da função.
            retorno = n.tipo; // Guarda retorno esperado.
            for (int i=0;i<n.filhos.size()-1;i++) declarar(n.filhos.get(i).texto,n.filhos.get(i).tipo); // Registra parâmetros.
            comando(n.filhos.get(n.filhos.size()-1)); // Valida corpo.
            if (!retorna(n.filhos.get(n.filhos.size()-1))) erro("Função sem retorno garantido: " + n.texto); // Exige retorno em todos os caminhos reconhecidos.
            fechar(); // Encerra função.
        }
        retorno = null; // Volta ao programa principal.
        abrir(); // Cria escopo principal.
        for (var n : raiz.filhos) if (!n.classe.equals("func")) comando(n); // Valida comandos externos.
        fechar(); // Termina a análise.
    }
    boolean retorna(Sintatico.No n) {
        if (n.classe.equals("return")) return true; // Retorno direto.
        if (n.classe.equals("if")) return n.filhos.size()==3 && retorna(n.filhos.get(1)) && retorna(n.filhos.get(2)); // Ambos os caminhos retornam.
        if (n.classe.equals("bloco")) for (var f:n.filhos) if (retorna(f)) return true; // Algum comando garante retorno.
        return false; // Não foi possível garantir retorno.
    }
    void comando(Sintatico.No n) {
        var f = n.filhos; // Atalho para os filhos.
        switch(n.classe) {
            case "var" -> { if (!f.isEmpty()) compativel(n.tipo,expressao(f.get(0))); declarar(n.texto,n.tipo); } // Declaração tipada.
            case "atrib" -> compativel(buscar(n.texto),expressao(f.get(0))); // Atribuição compatível.
            case "input" -> n.tipo=buscar(n.texto); // Entrada para variável existente.
            case "print" -> expressao(f.get(0)); // Verifica expressão de saída.
            case "return" -> { if (retorno==null) erro("Return fora de função"); compativel(retorno,expressao(f.get(0))); } // Valida retorno.
            case "bloco" -> { abrir(); for(var item:f) comando(item); fechar(); } // Escopo local.
            case "if","while" -> { compativel("bool",expressao(f.get(0))); for(int i=1;i<f.size();i++) comando(f.get(i)); } // Condição booleana.
            case "for" -> { abrir(); comando(f.get(0)); compativel("bool",expressao(f.get(1))); comando(f.get(2)); comando(f.get(3)); fechar(); } // Valida laço.
            default -> erro("Comando inválido neste escopo: " + n.classe); // Rejeita funções aninhadas.
        }
    }
    String expressao(Sintatico.No n) {
        var f=n.filhos; // Filhos da expressão.
        switch(n.classe) {
            case "literal" -> {} // O tipo já é conhecido.
            case "nome" -> n.tipo=buscar(n.texto); // Consulta a tabela.
            case "call" -> {
                var func=funcoes.get(n.texto); // Procura a assinatura.
                if(func==null) erro("Função não declarada: " + n.texto); // Verifica existência.
                if(f.size()!=func.filhos.size()-1) erro("Quantidade de argumentos incorreta"); // Verifica quantidade.
                for(int i=0;i<f.size();i++) compativel(func.filhos.get(i).tipo,expressao(f.get(i))); // Verifica os argumentos.
                n.tipo=func.tipo; // Resultado da chamada.
            }
            case "un" -> {
                String t=expressao(f.get(0)); // Tipo do operando.
                if(n.texto.equals("!")) compativel("bool",t); else if(!numero(t)) erro("Operador unário exige número"); // Confere operação.
                n.tipo=t; // Preserva tipo.
            }
            case "bin" -> {
                String a=expressao(f.get(0)), b=expressao(f.get(1)), op=n.texto; // Tipos e operador.
                if(op.equals("+") && (a.equals("string") || b.equals("string"))) n.tipo="string"; // Concatenação.
                else if(Set.of("&&","||").contains(op)) { compativel("bool",a); compativel("bool",b); n.tipo="bool"; } // Operadores lógicos.
                else if(Set.of("==","!=").contains(op)) { if(!a.equals(b) && !(numero(a)&&numero(b))) erro("Comparação incompatível"); n.tipo="bool"; } // Igualdade.
                else { if(!numero(a)||!numero(b)) erro("Operação exige números"); n.tipo=Set.of("<",">","<=",">=").contains(op)?"bool":a.equals("float")||b.equals("float")?"float":"int"; } // Aritmética e comparação.
            }
            default -> erro("Expressão inválida"); // Proteção contra nó inesperado.
        }
        return n.tipo; // Entrega tipo calculado.
    }
}
