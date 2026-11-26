# Guia rápido para apresentação

1. Main.java: lê o arquivo e chama as etapas na ordem correta. Se ocorrer um erro, mostra a fase e interrompe a compilação.
2. Lexico.java: usa uma expressão regular para reconhecer tokens. Cada token guarda texto, tipo e linha. Espaços e comentários são ignorados.
3. Sintatico.java: consome tokens e cria uma árvore de nós. Por exemplo, 2 + 3 * 4 cria uma soma cujo lado direito é uma multiplicação. A precedência garante o resultado correto.
4. Semantico.java: mantém mapas de nomes e tipos por escopo. Confere declarações, atribuições, argumentos, retornos e condições booleanas. Uma variável inexistente ou int recebendo string gera erro.
5. Gerador.java: percorre a árvore e traduz cada comando para Java. Por exemplo, print(x) torna-se System.out.println(m_x). O javac gera bytecode e a JVM executa esse código.

## Demonstração
Execute fatorial, digite 5 e mostre o resultado 120. Abra out/Programa.java para mostrar a tradução. Em seguida compile exemplos/erro_semantico.macs para demonstrar que o erro é detectado antes da geração.

## Perguntas comuns
- Token é um elemento léxico; nó é uma estrutura que representa partes do programa.
- Sintaxe verifica a forma; semântica verifica o significado e os tipos.
- Escopo delimita a região onde uma variável existe.
- O compilador é escrito em Java, mas a linguagem de entrada é MACSLang.
- O destino implementado é JVM, não x86 nativo; essa diferença deve ser comunicada ao professor.
