package codigo;

import java.io.IOException;
import static codigo.Tokens.*;

public class Parser {

    private Lexer lexer;
    private Tokens tokenActual;
    private StringBuilder log;

    public Parser(Lexer lexer) {
        this.lexer = lexer;
        this.log = new StringBuilder();
    }

    // Avanza al siguiente token
    private void avanzar() throws IOException {
        tokenActual = lexer.yylex();
    }

    // Verifica que el token actual sea el esperado y avanza
    private void match(Tokens esperado) throws IOException, ParseException {
        if (tokenActual == esperado) {
            log.append("Coincide: " + tokenActual +
                (lexer.lexeme != null ? " (" + lexer.lexeme + ")" : "") + "\n");
            lexer.lexeme = null;
            avanzar();
        } else {
            throw new ParseException("Se esperaba " + esperado + " pero se encontró " + tokenActual);
        }
    }

    // Punto de entrada
    public String analizar() throws IOException {
        avanzar();
        programa();
        log.append("✔ Análisis sintáctico exitoso.\n");
        return log.toString();
    }

    // programa → instruccion*
    private void programa() throws IOException, ParseException {
        while (tokenActual != null) {
            instruccion();
        }
    }

    // instruccion → declaracion | if_stmt | while_stmt
    private void instruccion() throws IOException, ParseException {
        if (tokenActual == Reservadas) {
            switch (lexer.lexeme) {
                case "int":
                    declaracion();
                    break;
                case "if":
                    ifStmt();
                    break;
                case "while":
                    whileStmt();
                    break;
                default:
                    throw new ParseException("Palabra reservada inesperada: " + lexer.lexeme);
            }
        } else {
            throw new ParseException("Se esperaba una instrucción, se encontró: " + tokenActual);
        }
    }

    // declaracion → 'int' Identificador '=' expresion ';'
    private void declaracion() throws IOException, ParseException {
        log.append(">> Declaración\n");
        match(Reservadas); // int
        match(Identificador);
        match(OperadorIgual);
        expresion();
        match(FinInstruccion);
    }

    // if_stmt → 'if' '(' expresion ')' '{' instruccion* '}' ('else' '{' instruccion* '}')?
    private void ifStmt() throws IOException, ParseException {
        log.append(">> If\n");
        match(Reservadas); // if
        match(ParentesisAbre);
        expresion();
        match(ParentesisCierra);
        match(LlaveAbre);
        while (tokenActual != null && tokenActual != LlaveCierra) {
            instruccion();
        }
        match(LlaveCierra);

        // else opcional
        if (tokenActual == Reservadas && "else".equals(lexer.lexeme)) {
            log.append(">> Else\n");
            match(Reservadas); // else
            match(LlaveAbre);
            while (tokenActual != null && tokenActual != LlaveCierra) {
                instruccion();
            }
            match(LlaveCierra);
        }
    }

    // while_stmt → 'while' '(' expresion ')' '{' instruccion* '}'
    private void whileStmt() throws IOException, ParseException {
        log.append(">> While\n");
        match(Reservadas); // while
        match(ParentesisAbre);
        expresion();
        match(ParentesisCierra);
        match(LlaveAbre);
        while (tokenActual != null && tokenActual != LlaveCierra) {
            instruccion();
        }
        match(LlaveCierra);
    }

    // expresion → termino (('+' | '-') termino)*
    private void expresion() throws IOException, ParseException {
        termino();
        while (tokenActual == OperadorSuma || tokenActual == OperadorResta) {
            avanzar();
            termino();
        }
    }

    // termino → factor (('*' | '/' | '^') factor)*
    private void termino() throws IOException, ParseException {
        factor();
        while (tokenActual == OperadorMultiplicacion ||
               tokenActual == OperadorDivision ||
               tokenActual == OperadorPotencia) {
            avanzar();
            factor();
        }
    }

    // factor → Numero | Identificador
    private void factor() throws IOException, ParseException {
        if (tokenActual == Numero) {
            log.append("  factor: " + lexer.lexeme + "\n");
            lexer.lexeme = null;
            avanzar();
        } else if (tokenActual == Identificador) {
            log.append("  factor: " + lexer.lexeme + "\n");
            lexer.lexeme = null;
            avanzar();
        } else {
            throw new ParseException("Se esperaba un número o identificador, se encontró: " + tokenActual);
        }
    }
}
