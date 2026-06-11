package codigo;
import static codigo.Tokens.*;
%%
%class Lexer
%type Tokens
L = [a-zA-Z]+
D = [0-9]+
espacio = [ \t\r\n]+
%{
    public String lexeme;
%}
%%
(int|if|else|while) { lexeme = yytext(); return Reservadas; }
{espacio}           { /* ignore */ }
"//".*              { /* ignore */ }
"="  { return OperadorIgual; }
"+"  { return OperadorSuma; }
"-"  { return OperadorResta; }
"*"  { return OperadorMultiplicacion; }
"/"  { return OperadorDivision; }
"^"  { return OperadorPotencia; }
";"  { return FinInstruccion; }
"("  { return ParentesisAbre; }
")"  { return ParentesisCierra; }
"{"  { return LlaveAbre; }
"}"  { return LlaveCierra; }
{L}({L}|{D})* { lexeme = yytext(); return Identificador; }
{D}+           { lexeme = yytext(); return Numero; }
.              { return ERROR; }