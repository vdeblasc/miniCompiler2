/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package MiniCompiler;

import java.nio.file.*;
import java.util.*;

/**
 *
 * @author tinod
 */
public class MiniCompiler {

    public static void main(String[] args) throws Exception {
     if (args.length != 1) {
            System.out.println("Uso: java edu.tpcompiler.MiniCompiler <archivo_fuente>");
            return;
        }

        String src = Files.readString(Path.of(args[0]));
        lexer lx = new lexer(src);
        List<token> tokens = lx.scanAll();

        boolean lexErr = false;
        for (token t : tokens) {
            if (t.type == tokenType.ERROR) {
                lexErr = true;
                System.err.println("Error léxico [línea " + t.line + ", col " + t.col + "]: " + t.lexeme);
            }
        }
        if (lexErr) {
            System.err.println("Abortado por errores léxicos.");
            return;
        }

        parser ps = new parser(tokens);
        ps.parseProgram();
    }
}

