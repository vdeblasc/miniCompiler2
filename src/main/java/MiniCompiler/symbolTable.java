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
public class symbolTable {
    public final Map<String,symbol> symbols = new LinkedHashMap<>();

    public boolean declare(String name, String type, int line){
        return declare(name, type, "global", line);
    }

    public boolean declare(String name, String type, String scope, int line){
        if(symbols.containsKey(name)) return false;
        symbols.put(name, new symbol(name, type, scope, line));
        return true;
    }

    public symbol lookup(String name){ return symbols.get(name); }

    public void print(){
        System.out.println("\nTabla de Símbolos:");
        System.out.println(String.format("%-15s %-8s %-10s %-10s %-6s",
                "Nombre","Tipo","Valor","Ámbito","Línea"));
        for (symbol s: symbols.values()){
            System.out.println(String.format("%-15s %-8s %-10s %-10s %-6d",
                    s.name, s.type, s.value==null?"-":s.value.toString(), s.scope, s.declLine));
        }
    }
}
