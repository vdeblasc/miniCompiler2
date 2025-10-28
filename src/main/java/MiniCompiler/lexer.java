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
public class lexer {
    private final String src;
    private int i = 0, line = 1, col = 1;
    private boolean hadUnclosedBlockComment = false;

    private static final java.util.Map<String, tokenType> keywords =
        java.util.Map.<String, tokenType>ofEntries(
            java.util.Map.entry("long",   tokenType.LONG),
            java.util.Map.entry("double", tokenType.DOUBLE),
            java.util.Map.entry("if",     tokenType.IF),
            java.util.Map.entry("then",   tokenType.THEN),
            java.util.Map.entry("else",   tokenType.ELSE),
            java.util.Map.entry("while",  tokenType.WHILE),
            java.util.Map.entry("break",  tokenType.BREAK),
            java.util.Map.entry("read",   tokenType.READ),
            java.util.Map.entry("write",  tokenType.WRITE),
            java.util.Map.entry("true",   tokenType.TRUE),
            java.util.Map.entry("false",  tokenType.FALSE)
        );

    public lexer(String src) { this.src = src; }

    public List<token> scanAll() {
        List<token> out = new ArrayList<>();
        token t;
        while ((t = next()).type != tokenType.EOF) out.add(t);
        out.add(t); // EOF
        if (hadUnclosedBlockComment)
            out.add(new token(tokenType.ERROR, "comentario sin cierre", line, col));
        return out;
    }

    private token next() {
        skipWhitespaceAndComments();
        if (eof()) return new token(tokenType.EOF, "", line, col);

        int startLine = line, startCol = col;
        char c = advance();

        // Identificadores y keywords (máx 32 chars)
        if (isAlpha(c) || c == '_') {
            StringBuilder sb = new StringBuilder();
            sb.append(c);
            while (!eof() && (isAlphaNum(peek()) || peek() == '_')) sb.append(advance());
            String lx = sb.toString();
            if (lx.length() > 32)
                return new token(tokenType.ERROR, "identificador demasiado largo (>32): " + lx, startLine, startCol);
            tokenType kw = keywords.get(lx);
            if (kw != null) return new token(kw, lx, startLine, startCol);
            return new token(tokenType.IDENT, lx, startLine, startCol);
        }

        // Números
        if (isDigit(c)) {
            StringBuilder sb = new StringBuilder();
            sb.append(c);
            while (!eof() && isDigit(peek())) sb.append(advance());
            boolean isReal = false;
            if (!eof() && peek() == '.') {
                isReal = true;
                sb.append(advance());
                if (!eof() && isDigit(peek())) {
                    while (!eof() && isDigit(peek())) sb.append(advance());
                } else sb.append('0');
            }
            return new token(isReal ? tokenType.REAL : tokenType.INT, sb.toString(), startLine, startCol);
        }

        // Cadenas
        if (c == '"') {
            StringBuilder sb = new StringBuilder();
            while (!eof() && peek() != '"') {
                char p = advance();
                if (p == '\\' && !eof()) sb.append('\\').append(advance());
                else sb.append(p);
            }
            if (eof()) return new token(tokenType.ERROR, "cadena sin cierre", startLine, startCol);
            advance();
            return new token(tokenType.STRING, sb.toString(), startLine, startCol);
        }

        // Operadores de dos caracteres
        if (!eof()) {
            char p = peek();
            if (c == '>' && p == '=') { advance(); return new token(tokenType.GE, ">=", startLine, startCol); }
            if (c == '<' && p == '=') { advance(); return new token(tokenType.LE, "<=", startLine, startCol); }
            if (c == '=' && p == '=') { advance(); return new token(tokenType.EQEQ, "==", startLine, startCol); }
            if (c == '!' && p == '=') { advance(); return new token(tokenType.NEQ, "!=", startLine, startCol); }
            if (c == '<' && p == '>') { advance(); return new token(tokenType.ANGLENE, "<>", startLine, startCol); }
            if (c == '&' && p == '&') { advance(); return new token(tokenType.ANDAND, "&&", startLine, startCol); }
            if (c == '|' && p == '|') { advance(); return new token(tokenType.OROR, "||", startLine, startCol); }
            if (c == '+' && p == '=') { advance(); return new token(tokenType.PLUSEQ, "+=", startLine, startCol); }
            if (c == '-' && p == '=') { advance(); return new token(tokenType.MINEQ, "-=", startLine, startCol); }
            if (c == '*' && p == '=') { advance(); return new token(tokenType.STAREQ, "*=", startLine, startCol); }
            if (c == '/' && p == '=') { advance(); return new token(tokenType.SLASHEQ, "/=", startLine, startCol); }
        }

        // Un carácter
        switch (c) {
            case '+': return new token(tokenType.PLUS, "+", startLine, startCol);
            case '-': return new token(tokenType.MINUS, "-", startLine, startCol);
            case '*': return new token(tokenType.STAR, "*", startLine, startCol);
            case '/': return new token(tokenType.SLASH, "/", startLine, startCol);
            case '>': return new token(tokenType.GT, ">", startLine, startCol);
            case '<': return new token(tokenType.LT, "<", startLine, startCol);
            case '=': return new token(tokenType.ASSIGN, "=", startLine, startCol);
            case '!': return new token(tokenType.NOT, "!", startLine, startCol);
            case '(': return new token(tokenType.LPAREN, "(", startLine, startCol);
            case ')': return new token(tokenType.RPAREN, ")", startLine, startCol);
            case '{': return new token(tokenType.LBRACE, "{", startLine, startCol);
            case '}': return new token(tokenType.RBRACE, "}", startLine, startCol);
            case ';': return new token(tokenType.SEMI, ";", startLine, startCol);
            case ',': return new token(tokenType.COMMA, ",", startLine, startCol);
        }

        return new token(tokenType.ERROR, "carácter inválido '" + c + "'", startLine, startCol);
    }

    private void skipWhitespaceAndComments() {
        while (!eof()) {
            char c = peek();
            if (c == ' ' || c == '\t' || c == '\r') { advance(); continue; }
            if (c == '\n') { advance(); line++; col = 1; continue; }
            if (c == '/' && peek2() == '/') {
                while (!eof() && peek() != '\n') advance();
                continue;
            }
            if (c == '/' && peek2() == '*') {
                advance(); advance();
                int depth = 1;
                while (!eof() && depth > 0) {
                    char d = advance();
                    if (d == '\n') { line++; col = 1; }
                    if (d == '/' && peek() == '*') { depth++; advance(); }
                    else if (d == '*' && peek() == '/') { depth--; advance(); }
                }
                if (depth > 0) hadUnclosedBlockComment = true;
                continue;
            }
            break;
        }
    }

    private boolean eof() { 
        return i >= src.length(); 
    }
    private char peek() { 
        return src.charAt(i); 
    }
    private char peek2() { 
        return (i + 1 < src.length()) ? src.charAt(i + 1) : '\0'; 
    }
    private char advance() { 
        char c = src.charAt(i++); col++; return c; 
    }
    private boolean isAlpha(char c) {
        return Character.isLetter(c); 
    }
    private boolean isDigit(char c) { 
        return Character.isDigit(c); 
    }
    private boolean isAlphaNum(char c) { 
        return isAlpha(c) || isDigit(c); 
    }
    
}
