/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package MiniCompiler;

/**
 *
 * @author tinod
 */
public class symbol {
   public final String name;
    public final String type;     // "long" | "double"
    public final String scope;    // "global" por ahora
    public final int declLine;
    public Object value;          // guarda literales si se asignan

    public symbol(String n, String t, String sc, int ln){
        name = n; type = t; scope = sc; declLine = ln;
    }
}
