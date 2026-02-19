package rs.ac.bg.etf.pp1;

import org.apache.log4j.Logger;
import rs.ac.bg.etf.pp1.ast.*;
import rs.etf.pp1.symboltable.Tab;
import rs.etf.pp1.symboltable.concepts.Obj;
import rs.etf.pp1.symboltable.concepts.Struct;

public class SemAnalyzer extends VisitorAdaptor {

    private boolean errorDetected = false;
    
    int nVars;

    Logger log = Logger.getLogger(getClass());

	private Obj currentProgram;

	private Struct currentType;

	private int constant;

	private Struct constantType;
	
	private Struct boolType = Tab.find("bool").getType();

	private Obj currentMethod;

	private boolean mainHappened = false;
	
	private Obj currentEnum = null;
	
	private int enumNextValue = 0;

    /* LOG MESSAGES */

    public void report_error(String message, SyntaxNode info) {
        errorDetected = true;
        StringBuilder msg = new StringBuilder(message);
        int line = (info == null) ? 0 : info.getLine();
        if (line != 0)
            msg.append(" na liniji ").append(line);
        log.error(msg.toString());
    }

    public void report_info(String message, SyntaxNode info) {
        StringBuilder msg = new StringBuilder(message);
        int line = (info == null) ? 0 : info.getLine();
        if (line != 0)
            msg.append(" na liniji ").append(line);
        log.info(msg.toString());
    }

    public boolean passed() {
    	return !errorDetected;
    }
    
    /* SEMANTIC PASS CODE */
    
    @Override
    public void visit(ProgramName programName) {
    	currentProgram = Tab.insert(Obj.Prog, programName.getI1(), Tab.noType);
    	Tab.openScope();
    }
    
    @Override
    public void visit(Program program) {
    	nVars = Tab.currentScope.getnVars();
    	Tab.chainLocalSymbols(currentProgram);
    	Tab.closeScope();
    	currentProgram = null;
    	
    	if(!mainHappened)
    		report_error("Program nema main metodu",program);
    }
    
    /* CONST DECLARATIONS */
    
    @Override
    public void visit(ConDecl conDecl) {
    	Obj conObj = Tab.find(conDecl.getI1());
    	if(Tab.currentScope.findSymbol(conDecl.getI1()) != null) {
    		report_error("Dvostruka definicija konstante: " + conDecl.getI1(), conDecl);

    	}
    	else {
    		if(constantType.assignableTo(currentType)) {
		    	conObj = Tab.insert(Obj.Con, conDecl.getI1(), currentType);
		    	conObj.setAdr(constant);
	    	}
    		else {
        		report_error("Neadekvatna dodela konstanti: " + conDecl.getI1(), conDecl);
    		}
    	}
    }
    
    @Override
    public void visit(Constant_n constant_n) {
    	constant = constant_n.getN1();
    	constantType = Tab.intType;
    }
    
    @Override
    public void visit(Constant_c constant_c) {
    	constant = constant_c.getC1();
    	constantType = Tab.charType;

    }
    
    @Override
    public void visit(Constant_b constant_b) {
    	constant = constant_b.getB1();
    	constantType = boolType;

    }
    
    /* VARIABLE DECLARATIONS */
    
    @Override
    public void visit(VarDecl_var varDecl_var) {
    	Obj varObj =  null;
    	if(currentMethod == null) {
    		varObj = Tab.find(varDecl_var.getI1());
    	}
    	else {
    		varObj = Tab.currentScope().findSymbol(varDecl_var.getI1());
    	}
    	
    	if(varObj == null || varObj == Tab.noObj) {
    		varObj = Tab.insert(Obj.Var, varDecl_var.getI1(), currentType);
    	}
    	else {
    		report_error("Dvostruka definicija promenljive: " + varDecl_var.getI1(), varDecl_var);
    	}
    }
    
    public void visit(VarDecl_array varDecl_array) {
    	Obj varObj =  null;
    	if(currentMethod == null) {
    		varObj = Tab.find(varDecl_array.getI1());
    	}
    	else {
    		varObj = Tab.currentScope().findSymbol(varDecl_array.getI1());
    	}
    	if(varObj == null || varObj == Tab.noObj) {
    		varObj = Tab.insert(Obj.Var, varDecl_array.getI1(), new Struct(Struct.Array, currentType));
    	}
    	else {
    		report_error("Dvostruka definicija promenljive: " + varDecl_array.getI1(), varDecl_array);
    	}
    }
    
    /* METHODS DECLARATIONS */
    @Override
    public void visit(MethodName methodName) {
    	if(methodName.getI1().equalsIgnoreCase("main"))
    		mainHappened = true;
    	methodName.obj = currentMethod = Tab.insert(Obj.Meth, methodName.getI1(), Tab.noType);
    	Tab.openScope();
    }
    
    @Override
    public void visit(MethodDecl methodDecl) {
    	Tab.chainLocalSymbols(currentMethod);
    	Tab.closeScope();
    	currentMethod = null;
    }
    
    @Override
    public void visit(Type type) {
    	Obj typeObj = Tab.find(type.getI1());
    	if(typeObj == Tab.noObj) {
    		report_error("Nepostojeci tip podatka: " + type.getI1(), type);
    		type.struct = currentType = Tab.noType;
    	}
    	else if(typeObj.getKind() !=  Obj.Type) {
    		report_error("Neadekvatan tip podatka: " + type.getI1(), type);
    		type.struct = currentType = Tab.noType;
    	}
    	else
    		type.struct = currentType = typeObj.getType();
    }
    
    /* CONTEXT CONDITIONS */
    //Designator
    @Override
    public void visit(Designator_var designator_var) {
        Obj varObj = Tab.find(designator_var.getI1());

        if (varObj == Tab.noObj) {
            report_error("Pristup nedefinisanom identifikatoru " + designator_var.getI1(), designator_var);
            designator_var.obj = Tab.noObj;
        }
        else if (varObj.getKind() != Obj.Var && varObj.getKind() != Obj.Con && varObj.getKind() != Obj.Meth) {
            report_error("Neadekvatan identifikator " + designator_var.getI1(), designator_var);
            designator_var.obj = Tab.noObj;
        }
        else {
            if (varObj.getKind() == Obj.Var) {
                if (varObj.getLevel() == 0) {
                    report_info("Pristup globalnoj promenljivoj: " + varObj.getName() + " [Kind: " + varObj.getKind() + "]", designator_var);
                } else {
                    report_info("Pristup lokalnoj promenljivoj: " + varObj.getName() + " [Kind: " + varObj.getKind() + "]", designator_var);
                }
            }
            else if (varObj.getKind() == Obj.Con) {
                report_info("Pristup simbolickoj konstanti: " + varObj.getName() + " [Kind: " + varObj.getKind() + "]", designator_var);
            }

            designator_var.obj = varObj;
        }
    }

    
    @Override
    public void visit(DesignatorArrayName designatorArrayName) {
    	Obj arrObj = Tab.find(designatorArrayName.getI1());
    	if(arrObj == Tab.noObj) {
    		report_error("Pristup nedefinisanoj promenljivi " + designatorArrayName.getI1(), designatorArrayName);
    		designatorArrayName.obj = Tab.noObj;
    	}
    	else if(arrObj.getKind() != Obj.Var || arrObj.getKind() == Struct.Array) {
    		report_error("Neadekvatna promenljiva niza " + designatorArrayName.getI1(), designatorArrayName);
    		designatorArrayName.obj = Tab.noObj;


    	}
    	else {
    		designatorArrayName.obj = arrObj;
    	}
    }
    
    @Override
    public void visit(Designator_elem designator_elem) {
    	Obj arrObj = designator_elem.getDesignatorArrayName().obj;
    	if(arrObj == Tab.noObj)
    		designator_elem.obj = Tab.noObj;
    	else if (!(designator_elem.getExpr().struct.equals(Tab.intType) || designator_elem.getExpr().struct.getKind() == Struct.Enum)) {
    	    report_error("Indeksiranje sa ne-int vrednosti [Designator_elem]", designator_elem);
    	    designator_elem.obj = Tab.noObj;
    	}

    	else {
    		designator_elem.obj = new Obj(Obj.Elem, arrObj.getName() + "[$]", arrObj.getType().getElemType());
    	}
    }
    
    @Override
    public void visit(Designator_dot designator_dot) {
        String enumName = designator_dot.getI1();
        String constName = designator_dot.getI2();
        Obj left = Tab.find(enumName);
        if (left == Tab.noObj) {
            report_error("Nepostojeci identifikator (enum): " + enumName, designator_dot);
            designator_dot.obj = Tab.noObj;
            return;
        }
        if (left.getKind() != Obj.Type || left.getType().getKind() != Struct.Enum) {
            report_error("Leva strana '.' mora biti enum tip: " + enumName, designator_dot);
            designator_dot.obj = Tab.noObj;
            return;
        }
        // Nadji konstantu medju lokalima enum tipa
        Obj found = null;
        for (Obj o : left.getLocalSymbols()) {
            if (o.getName().equals(constName) && o.getKind() == Obj.Con) {
                found = o;
                break;
            }
        }
        if (found == null) {
            report_error("Nepostojeca enum konstanta: " + enumName + "." + constName, designator_dot);
            designator_dot.obj = Tab.noObj;
            return;
        }
        report_info("Pristup simbolickoj konstanti: " + enumName + "." + found.getName() + " [Kind: " + found.getKind() + "]", designator_dot);
        designator_dot.obj = found; // tip je int
    }
    
    @Override
    public void visit(Designator_len designator_len) {
        Obj arrObj = Tab.find(designator_len.getI1());
        if (arrObj == Tab.noObj) {
            report_error("Pristup nedefinisanom nizu (length): " + designator_len.getI1(), designator_len);
            designator_len.obj = Tab.noObj;
            return;
        }
        if (arrObj.getKind() != Obj.Var || arrObj.getType().getKind() != Struct.Array) {
            report_error("length se moze koristiti samo nad nizom: " + designator_len.getI1(), designator_len);
            designator_len.obj = Tab.noObj;
            return;
        }
        if (arrObj.getLevel() == 0) {
            report_info("Pristup globalnoj promenljivoj: " + arrObj.getName() + " [Kind: " + arrObj.getKind() + "]", designator_len);
        } else {
            report_info("Pristup lokalnoj promenljivoj: " + arrObj.getName() + " [Kind: " + arrObj.getKind() + "]", designator_len);
        }
        designator_len.obj = arrObj;  
    }
    
    //FactorBase
    @Override 
    public void visit(FactorBase_char fbc) {
    	fbc.struct = Tab.charType;
    }
    
    @Override 
    public void visit(FactorBase_num fbc) {
    	fbc.struct = Tab.intType;
    }
    
    @Override 
    public void visit(FactorBase_bool fbc) {
    	fbc.struct = boolType;
    }
    
    @Override
    public void visit(FactorBase_design fbc) {
        Obj d = (fbc.getDesignator() == null) ? null : fbc.getDesignator().obj;
        if (d == null || d == Tab.noObj) {
            fbc.struct = Tab.noType;
            return;
        }

        if (fbc.getDesignator() instanceof Designator_len) {
            fbc.struct = Tab.intType;
            return;
        }

        if (fbc.getFactorCallOpt() instanceof FactorCallOpt_call) {
            if (d.getKind() != Obj.Meth) {
                report_error("Poziv ne-metode: " + d.getName(), fbc);
                fbc.struct = Tab.noType;
                return;
            }
            Struct ret = d.getType();
            fbc.struct = (ret != null) ? ret : Tab.noType;
            return;
        }

        Struct t = d.getType();
        fbc.struct = (t != null) ? t : Tab.noType;
    }
    
    @Override 
    public void visit(FactorBase_new fbc) {
    	if(!(fbc.getExpr().struct.equals(Tab.intType))) {
    		report_error("Velicina niza nije int tipa ", fbc);
    		fbc.struct = Tab.noType;
    	}
    	else {
    		fbc.struct = new Struct(Struct.Array, currentType);
    	}
    }
    
    @Override 
    public void visit(FactorBase_paren fbc) {
    	fbc.struct = fbc.getExpr().struct;
    }
    
    @Override 
    public void visit(Factor factor) {
    	if(factor.getUnaryExpr() instanceof UnaryExpr_minus) {
    		Struct t = intLike(factor.getFactorBase().struct);
    	    if (t.equals(Tab.intType))
    	    	factor.struct = Tab.intType;
    		else {
    			report_error("Nije moguce negirati ne-int vrednost", factor);
    			factor.struct = Tab.noType;
    		}
    	}
    	else
    		factor.struct = factor.getFactorBase().struct;
    }
    
    @Override
    public void visit(MulopFactorList_factor mulopFactorList_factor) {
    	mulopFactorList_factor.struct = mulopFactorList_factor.getFactor().struct;
    }
    
    @Override
    public void visit(MulopFactorList_mul mulopFactorList_mul) {
    	Struct left = intLike(mulopFactorList_mul.getMulopFactorList().struct);
    	Struct right = intLike(mulopFactorList_mul.getFactor().struct);
    	if(left.equals(Tab.intType) && right.equals(Tab.intType))
    		mulopFactorList_mul.struct = Tab.intType;
    	else {
    		report_error("Mulop operacija dve ne-int vrednosti", mulopFactorList_mul);
    		mulopFactorList_mul.struct = Tab.noType;
    	}
    }
    
    @Override
    public void visit(Term term) {
    	term.struct = term.getMulopFactorList().struct;
    }
    
    @Override
    public void visit(AddExpr_one addExpr_one) {
    	addExpr_one.struct = addExpr_one.getTerm().struct;
    }
    
    @Override
    public void visit(AddExpr_more addExpr_more) {
    	Struct left = intLike(addExpr_more.getAddExpr().struct);
    	Struct right = intLike(addExpr_more.getTerm().struct);
    	if(left.equals(Tab.intType) && right.equals(Tab.intType))
    		addExpr_more.struct = Tab.intType;
    	else {
    		report_error("Addop operacija dve ne-int vrednosti", addExpr_more);
    		addExpr_more.struct = Tab.noType;
    	}
    }
    
    @Override
    public void visit(Expr_add expr_add) {
    	expr_add.struct = expr_add.getAddExpr().struct;
    }
    
    //Designator Statements
    @Override
    public void visit(DesignatorStatement_assign designatorStatement_assign) {
    	int kind  = designatorStatement_assign.getDesignator().obj.getKind();
    	if(kind != Obj.Var && kind != Obj.Elem) 
    		report_error("Dodela u neadekvatnu promenljivu " + designatorStatement_assign.getDesignator().obj.getName(), designatorStatement_assign);
    	else {
    	    Struct dst = designatorStatement_assign.getDesignator().obj.getType();
    	    Struct src = designatorStatement_assign.getExpr().struct;

    	    boolean ok = src.assignableTo(dst);

    	    // ENUM <- INT 
    	    if (!ok && dst.getKind() == Struct.Enum && src.equals(Tab.intType)) {
    	        ok = true;
    	    }

    	    // INT <- ENUM
    	    if (!ok && dst.equals(Tab.intType) && src.getKind() == Struct.Enum) {
    	        ok = true;
    	    }

    	    if (!ok) {
    	        report_error("Neadekvatna dodela vrednosti " + designatorStatement_assign.getDesignator().obj.getName(), designatorStatement_assign);
    	    }
    	}
    }
    
    @Override
    public void visit(DesignatorStatement_inc designatorStatement_inc) {
        int kind = designatorStatement_inc.getDesignator().obj.getKind();
        if (kind != Obj.Var && kind != Obj.Elem)
            report_error("Inkrement neadekvatne promenljive: " + designatorStatement_inc.getDesignator().obj.getName(), designatorStatement_inc);
        else if (!designatorStatement_inc.getDesignator().obj.getType().equals(Tab.intType))
            report_error("Inkrement ne int promenljive: " + designatorStatement_inc.getDesignator().obj.getName(), designatorStatement_inc);
    }

    @Override
    public void visit(DesignatorStatement_dec designatorStatement_dec) {
        int kind = designatorStatement_dec.getDesignator().obj.getKind();
        if (kind != Obj.Var && kind != Obj.Elem)
            report_error("Dekrement neadekvatne promenljive: " + designatorStatement_dec.getDesignator().obj.getName(),designatorStatement_dec);
        else if (!designatorStatement_dec.getDesignator().obj.getType().equals(Tab.intType))
            report_error("Inkrement ne int promenljive: " + designatorStatement_dec.getDesignator().obj.getName(),designatorStatement_dec);
    }
    
    //Statements
    @Override
    public void visit(Statement_read statement_read) {
    	int kind = statement_read.getDesignator().obj.getKind();
    	Struct type = statement_read.getDesignator().obj.getType();
        if (kind != Obj.Var && kind != Obj.Elem)
            report_error("Read neadekvatne promenljive: " + statement_read.getDesignator().obj.getName(), statement_read);
        else if (!type.equals(Tab.intType) && !type.equals(Tab.charType) && !type.equals(boolType))
            report_error("Read ne int/char/bool promenljive: " + statement_read.getDesignator().obj.getName(), statement_read);
    }
    
    @Override
    public void visit(Statement_print1 statement_print1) {
        Struct ltype = statement_print1.getExpr().struct;
        if (ltype == null) ltype = Tab.noType;
        if (!ltype.equals(Tab.intType) && !ltype.equals(Tab.charType) && !ltype.equals(boolType))
            report_error("Print operacija ne int/char/bool izraza", statement_print1);
    }

    @Override
    public void visit(Statement_print2 statement_print2) {
        Struct ltype = statement_print2.getExpr().struct;
        if (ltype == null) ltype = Tab.noType;
        if (!ltype.equals(Tab.intType) && !ltype.equals(Tab.charType) && !ltype.equals(boolType))
            report_error("Print operacija ne int/char/bool izraza", statement_print2);
    }

    //Enum
    @Override
    public void visit(EnumDecList enumDecList) {
        String enumName = enumDecList.getI1();
        String firstConstName = enumDecList.getI2();
        if (Tab.currentScope().findSymbol(enumName) != null) {
            report_error("Dvostruka definicija enum-a: " + enumName, enumDecList);
            return;
        }
        Struct enumStruct = new Struct(Struct.Enum);
        Obj enumTypeObj = Tab.insert(Obj.Type, enumName, enumStruct);
        
        Tab.openScope();
        enumNextValue = 0;
        java.util.HashSet<Integer> usedVals = new java.util.HashSet<>();

        int v0 = resolveEnumConstValue(enumDecList.getEnumDecl());
        insertEnumConst(firstConstName, v0, usedVals, enumDecList);
        processEnumDeclMore(enumDecList.getEnumDeclMore(), usedVals);

        Tab.chainLocalSymbols(enumTypeObj);
        Tab.closeScope();
    }

    private int resolveEnumConstValue(EnumDecl enumDecl) {
        if (enumDecl instanceof EnumDecl_c) {
            int v = ((EnumDecl_c) enumDecl).getN1();
            enumNextValue = v + 1;
            return v;
        }
        return enumNextValue++;
    }

    private void insertEnumConst(String name, int value, java.util.HashSet<Integer> usedVals, SyntaxNode infoNode) {
        if (Tab.currentScope().findSymbol(name) != null) {
            report_error("Dvostruka definicija enum konstante: " + name, infoNode);
            return;
        }
        if (usedVals.contains(value)) {
            report_error("Enum konstanta ima nejedinstvenu vrednost: " + name + " = " + value, infoNode);
            return;
        }

        Obj c = Tab.insert(Obj.Con, name, Tab.intType);
        c.setAdr(value);
        usedVals.add(value);
    }

    private void processEnumDeclMore(EnumDeclMore more, java.util.HashSet<Integer> usedVals) {
        if (more instanceof EnumDeclMore_e) return;

        EnumDeclMore_comma m = (EnumDeclMore_comma) more;

        String name = m.getI1();
        int val = resolveEnumConstValue(m.getEnumDecl());
        insertEnumConst(name, val, usedVals, m);

        processEnumDeclMore(m.getEnumDeclMore(), usedVals);
    }
    
    //Ternarni operator
    @Override
    public void visit(CondFactOpt_e opt) {
        opt.struct = Tab.noType;
    }

    @Override
    public void visit(CondFactOpt_rel opt) {
        opt.struct = boolType;
    }

    @Override
    public void visit(CondFact_expr cf) {
        Struct left = intLike(cf.getAddExpr().struct);

        if (cf.getCondFactOpt() instanceof CondFactOpt_e) {
            if (!left.equals(boolType)) {
                report_error("Uslov mora biti bool", cf);
                cf.struct = Tab.noType;
            } else {
                cf.struct = boolType;
            }
            return;
        }

        CondFactOpt_rel rel = (CondFactOpt_rel) cf.getCondFactOpt();
        Struct right = intLike(rel.getAddExpr().struct);

        boolean ok =
                (left.equals(Tab.intType) && right.equals(Tab.intType)) ||
                (left.equals(Tab.charType) && right.equals(Tab.charType)) ||
                (left.equals(boolType) && right.equals(boolType));

        if (!ok) {
            report_error("Neadekvatni tipovi u relacijskom izrazu", cf);
            cf.struct = Tab.noType;
        } else {
            cf.struct = boolType;
        }
    }
    
    @Override
    public void visit(Expr_tern expr) {
        Struct cond = expr.getCondFact().struct;
        if (cond == null) cond = Tab.noType;

        if (!cond.equals(boolType)) {
            report_error("Uslov ternarnog operatora mora biti bool", expr);
            expr.struct = Tab.noType;
            return;
        }

        Struct t1 = expr.getExpr().struct;
        Struct t2 = expr.getExpr1().struct; 
        if (t1 == null) t1 = Tab.noType;
        if (t2 == null) t2 = Tab.noType;

        t1 = intLike(t1);
        t2 = intLike(t2);

        if (t1.equals(t2)) {
            expr.struct = t1;
        } else {
            report_error("Nekompatibilni tipovi u ternarnom operatoru", expr);
            expr.struct = Tab.noType;
        }
    }
    
    private Struct intLike(Struct s) {
        if (s == null) return Tab.noType;
        return (s.getKind() == Struct.Enum) ? Tab.intType : s;
    }
 
}
