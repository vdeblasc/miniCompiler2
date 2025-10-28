/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package MiniCompiler;

/**
 *
 * @author tinod
 */
public enum tokenType {
     // Palabras reservadas
    LONG, DOUBLE, IF, THEN, ELSE, WHILE, BREAK, READ, WRITE,
    // Literales e id
    IDENT, INT, REAL, STRING, TRUE, FALSE,
    // Operadores aritméticos
    PLUS, MINUS, STAR, SLASH,
    // Asignaciones compuestas
    PLUSEQ, MINEQ, STAREQ, SLASHEQ,
    // Relacionales y lógicos
    GT, LT, GE, LE, EQEQ, NEQ, ANGLENE,
    ANDAND, OROR, NOT,
    // Asignación simple y puntuación
    ASSIGN,
    LPAREN, RPAREN, LBRACE, RBRACE, SEMI, COMMA,
    // Fin y error
    EOF, ERROR
}
