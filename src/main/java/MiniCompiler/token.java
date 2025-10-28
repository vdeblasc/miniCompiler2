/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package MiniCompiler;

/**
 *
 * @author tinod
 */
public class token {
    public final tokenType type;
    public final String lexeme;
    public final int line, col;
    public token(tokenType t, String lx, int ln, int cl) {
        type = t; lexeme = lx; line = ln; col = cl;
    } 
    @Override
    public String toString(){
        return type + "('" + lexeme + "')@" + line + ":" + col;
    }    
        
}
