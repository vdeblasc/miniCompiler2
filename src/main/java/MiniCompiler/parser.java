/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package MiniCompiler;

import java.util.*;
/**
 *
 * @author tinod
 */
public class parser {
    private final List<token> toks; private int p=0;
    public final symbolTable symtab = new symbolTable();
    public boolean hadSyntaxError=false;
    public parser(List <token> tokens){ this.toks=tokens; }
    public void parseProgram(){ 
    while (!match(tokenType.EOF)) {
            if (check(tokenType.LONG) || check(tokenType.DOUBLE)) {
                declaration();
            } else {
                statement();
            }
        }
        if (!hadSyntaxError) {
            System.out.println("Análisis sintáctico correcto.");
        }
        symtab.print();
    }

    // decl: ("long"|"double") ident ("," ident)* ";"
    private void declaration() {
        String type = null;
        if (match(tokenType.LONG)) type = "long";
        else if (match(tokenType.DOUBLE)) type = "double";
        else { error(peek(), "se esperaba tipo 'long' o 'double'"); syncToSemi(); return; }

        token id = consume(tokenType.IDENT, "se esperaba un identificador");
        if (id == null) { syncToSemi(); return; }

        if (!symtab.declare(id.lexeme, type, id.line)) {
            report("Error semántico", id, "identificador ya declarado: " + id.lexeme);
        }

        while (match(tokenType.COMMA)) {
            token id2 = consume(tokenType.IDENT, "se esperaba identificador después de ','");
            if (id2 == null) { syncToSemi(); return; }
            if (!symtab.declare(id2.lexeme, type, id2.line)) {
                report("Error semántico", id2, "identificador ya declarado: " + id2.lexeme);
            }
        }
        consume(tokenType.SEMI, "se esperaba ';' al final de la declaración");
    }

    // statement
    private void statement() {
        if (match(tokenType.LBRACE)) { // bloque
            while (!check(tokenType.RBRACE) && !check(tokenType.EOF)) statement();
            consume(tokenType.RBRACE, "se esperaba '}' al cerrar el bloque");
            return;
        }
        if (match(tokenType.READ)) {
            consume(tokenType.LPAREN, "se esperaba '('");
            token id = consume(tokenType.IDENT, "se esperaba un identificador en read()");
            if (id != null && symtab.lookup(id.lexeme) == null) {
                report("Error semántico", id, "variable no declarada: " + id.lexeme);
            }
            consume(tokenType.RPAREN, "se esperaba ')'");
            consume(tokenType.SEMI, "se esperaba ';' después de read()");
            return;
        }
        if (match(tokenType.WRITE)) {
            consume(tokenType.LPAREN, "se esperaba '('");
            expression();
            consume(tokenType.RPAREN, "se esperaba ')'");
            consume(tokenType.SEMI, "se esperaba ';' después de write()");
            return;
        }
        if (match(tokenType.IF)) {
            consume(tokenType.LPAREN, "se esperaba '('");
            expression();
            consume(tokenType.RPAREN, "se esperaba ')'");
            consume(tokenType.THEN, "se esperaba 'then'");
            statement();
            if (match(tokenType.ELSE)) {
                statement();
            }
            return;
        }
        if (match(tokenType.WHILE)) {
            consume(tokenType.LPAREN, "se esperaba '('");
            expression();
            consume(tokenType.RPAREN, "se esperaba ')'");
            statement();
            return;
        }
        // asignación: ident '=' expr ';'
        if (check(tokenType.IDENT)) {
            token id = advance();
            if (symtab.lookup(id.lexeme) == null) {
                report("Error semántico", id, "variable no declarada: " + id.lexeme);
            }
            consume(tokenType.ASSIGN, "se esperaba '=' en asignación");
            expression();
            consume(tokenType.SEMI, "se esperaba ';' al final de la asignación");
            return;
        }

        token t = advance();
        report("Error sintáctico", t, "instrucción no reconocida");
        syncToSemi();
    }

    // expresiones con precedencia
    private void expression() { or(); }

    private void or() { and(); while (match(tokenType.OROR)) and(); }
    private void and() { equality(); while (match(tokenType.ANDAND)) equality(); }

    private void equality() {
        comparison();
        while (match(tokenType.EQEQ) || match(tokenType.NEQ) || match(tokenType.ANGLENE)) {
            comparison();
        }
    }

    private void comparison() {
        term();
        while (match(tokenType.LT) || match(tokenType.GT) || match(tokenType.LE) || match(tokenType.GE)) {
            term();
        }
    }

    private void term() {
        factor();
        while (match(tokenType.PLUS) || match(tokenType.MINUS)) {
            factor();
        }
    }

    private void factor() {
        unary();
        while (match(tokenType.STAR) || match(tokenType.SLASH)) {
            unary();
        }
    }

    private void unary() {
        if (match(tokenType.NOT) || match(tokenType.MINUS)) {
            unary();
            return;
        }
        primary();
    }

    private void primary() {
        if (match(tokenType.INT) || match(tokenType.REAL) || match(tokenType.STRING) ||
            match(tokenType.TRUE) || match(tokenType.FALSE)) return;

        if (check(tokenType.IDENT)) {
            token id = advance();
            if (symtab.lookup(id.lexeme) == null) {
                report("Error semántico", id, "variable no declarada: " + id.lexeme);
            }
            return;
        }
        if (match(tokenType.LPAREN)) {
            expression();
            consume(tokenType.RPAREN, "se esperaba ')'");
            return;
        }
        token t = advance();
        report("Error sintáctico", t, "expresión no válida");
    }

    // utilidades
    private boolean match(tokenType tt) { if (check(tt)) { advance(); return true; } return false; }
    private boolean check(tokenType tt) { return peek().type == tt; }
    private token peek() { return toks.get(p); }
    private token previous() { return toks.get(p - 1); }
    private token advance() { if (!isAtEnd()) p++; return previous(); }
    private boolean isAtEnd() { return peek().type == tokenType.EOF; }

    private token consume(tokenType expected, String msg) {
        if (check(expected)) return advance();
        error(peek(), msg);
        return null;
    }

    private void error(token at, String msg) {
        hadSyntaxError = true;
        report("Error sintáctico", at, msg);
    }

    private void report(String kind, token at, String msg) {
        System.err.println(kind + " [línea " + at.line + ", col " + at.col + "]: " + msg);
    }

    private void syncToSemi() {
        while (!isAtEnd() && !check(tokenType.SEMI) && !check(tokenType.RBRACE)) advance();
        if (match(tokenType.SEMI)) { /* consume ';' */ }
    }
    
}
