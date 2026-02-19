package rs.ac.bg.etf.pp1;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.Reader;

import org.apache.log4j.Logger;

import java_cup.runtime.Symbol;
import rs.ac.bg.etf.pp1.ast.*;
import rs.ac.bg.etf.pp1.util.Log4JUtils;
import rs.etf.pp1.mj.runtime.Code;
import rs.etf.pp1.symboltable.*;
import rs.etf.pp1.symboltable.concepts.*;

public class Compiler {

	private static Log4JUtils logs = new Log4JUtils();

    public static void main(String[] args) throws Exception {

        Logger log = Logger.getLogger(Compiler.class);

        Reader br = null;

        try {
            File sourceCode = new File("test/program.mj");
            log.info("Compiling source file: " + sourceCode.getAbsolutePath());

            br = new BufferedReader(new FileReader(sourceCode));

            Yylex lexer = new Yylex(br);
            MJParser parser = new MJParser(lexer);

            Symbol s = parser.parse();   // AST construction
            Program prog = (Program) s.value;

            // print AST
            log.info(prog.toString(""));
            log.info("===================================");
            
            /* Init Symbol Table*/
            Tab.init();
            Struct boolType = new Struct(Struct.Bool);
            Obj boolObj = Tab.insert(Obj.Type, "bool", boolType);
            boolObj.setAdr(-1);
            boolObj.setLevel(-1);
            
            /* Semantic analysis*/
            SemAnalyzer sa = new SemAnalyzer();
            prog.traverseBottomUp(sa);
            
            /* Print Symbol Table*/
            log.info("===================================");
            Tab.dump();
            
            if (!parser.errorDetected && sa.passed()) {
            	/* Code Generating */
            	File objFile = new File("test/program.obj");
            	if (objFile.exists()) objFile.delete();

            	CodeGenerator codeGenerator = new CodeGenerator();
            	prog.traverseBottomUp(codeGenerator);

            	Code.dataSize = sa.nVars;
            	Code.mainPc = codeGenerator.getMainPc();
            	Code.write(new FileOutputStream(objFile));

                log.info("Generisanje uspesno zavrseno!");
            } else {
                log.error("Parsiranje NIJE uspesno zavrseno!");
            }

        } finally {
            if (br != null) {
                try {
                    br.close();
                } catch (Exception e) {
                    log.error(e.getMessage(), e);
                }
            }
        }
    }
}