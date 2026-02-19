package rs.ac.bg.etf.pp1;

import java_cup.runtime.Symbol;

%%

%{
    // information about position of token
    private Symbol new_symbol(int type) {
        return new Symbol(type, yyline+1, yycolumn);
    }

    // information about position of token
    private Symbol new_symbol(int type, Object value) {
        return new Symbol(type, yyline+1, yycolumn, value);
    }
%}

%cup
%line
%column

%xstate COMMENT

%eofval{
    return new_symbol(sym.EOF);
%eofval}

%%

/* --- whitespace & newlines --- */
[ \t\b\f]+     { }
\r?\n          { }      /* bitno: radi i za \n i za \r\n */

/* --- single-line comments --- */
"//"                { yybegin(COMMENT); }
<COMMENT>[^\r\n]*    { /* eat comment text */ }
<COMMENT>\r?\n       { yybegin(YYINITIAL); }

//* --- keywords (pre IDENT!) --- */
"program"   { return new_symbol(sym.PROG, yytext()); }
"const"     { return new_symbol(sym.CONST, yytext()); }
"enum"      { return new_symbol(sym.ENUM, yytext()); }
"void"      { return new_symbol(sym.VOID, yytext()); }
"read"      { return new_symbol(sym.READ, yytext()); }
"print"     { return new_symbol(sym.PRINT, yytext()); }
"new"       { return new_symbol(sym.NEW, yytext()); }
"length"    { return new_symbol(sym.LENGTH, yytext()); }

/* --- multi-char operators first --- */
"++"    { return new_symbol(sym.INC, yytext()); }
"--"    { return new_symbol(sym.DEC, yytext()); }

/* --- single-char operators --- */
"+"     { return new_symbol(sym.PLUS, yytext()); }
"-"     { return new_symbol(sym.MINUS, yytext()); }
"*"     { return new_symbol(sym.MUL, yytext()); }
"/"     { return new_symbol(sym.DIV, yytext()); }
"%"     { return new_symbol(sym.MOD, yytext()); }

">="    { return new_symbol(sym.GREATEROE, yytext()); }
"<="    { return new_symbol(sym.LESSOE, yytext()); }
">"     { return new_symbol(sym.GREATER, yytext()); }
"<"     { return new_symbol(sym.LESS, yytext()); }
"=="    { return new_symbol(sym.EQUALS, yytext()); }
"!="    { return new_symbol(sym.NEQUALS, yytext()); }

"="     { return new_symbol(sym.ASSIGN, yytext()); }

";"     { return new_symbol(sym.SEMI, yytext()); }
":"     { return new_symbol(sym.COLON, yytext()); }
","     { return new_symbol(sym.COMMA, yytext()); }
"."     { return new_symbol(sym.DOT, yytext()); }

"("     { return new_symbol(sym.LPAREN, yytext()); }
")"     { return new_symbol(sym.RPAREN, yytext()); }
"["     { return new_symbol(sym.LBRACKET, yytext()); }
"]"     { return new_symbol(sym.RBRACKET, yytext()); }

"?"     { return new_symbol(sym.QUESTION, yytext()); }

"{"     { return new_symbol(sym.LBRACE, yytext()); }
"}"     { return new_symbol(sym.RBRACE, yytext()); }


/* --- literals & identifiers --- */
[0-9]+              { return new_symbol(sym.NUMBER, Integer.valueOf(yytext())); }
"'"."'"             { return new_symbol(sym.CHARACTER, Character.valueOf(yytext().charAt(1))); }
("true"|"false")    { return new_symbol(sym.BOOL, yytext().equals("true") ? 1 : 0); }
[a-zA-Z][a-zA-Z0-9_]* { return new_symbol(sym.IDENT, yytext()); }

/* --- fallback --- */
. { System.err.println("Leksicka greska ("+yytext()+") u liniji "+(yyline+1)); }
