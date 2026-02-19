package rs.ac.bg.etf.pp1;

import java.util.ArrayDeque;
import java.util.Deque;

import rs.ac.bg.etf.pp1.ast.*;
import rs.etf.pp1.mj.runtime.Code;
import rs.etf.pp1.symboltable.Tab;
import rs.etf.pp1.symboltable.concepts.Obj;

public class CodeGenerator extends VisitorAdaptor {
	
	private int mainPC;
	
	private Deque<Integer> ternElse = new ArrayDeque<>();
	private Deque<Integer> ternEnd  = new ArrayDeque<>();
	
	public int getMainPc(){
		return this.mainPC;
	}
	
	@Override
	public void visit(MethodName methodName) {
		methodName.obj.setAdr(Code.pc);
		if(methodName.getI1().equalsIgnoreCase("main"))
			this.mainPC = Code.pc;
		
		Code.put(Code.enter);
		Code.put(methodName.obj.getLevel());
		Code.put(methodName.obj.getLocalSymbols().size());
	}
	
	@Override
	public void visit(MethodDecl methodDecl) {
		Code.put(Code.exit);
		Code.put(Code.return_);
	}
	
	//Statements
	
	@Override
	public void visit(Statement_print1 s) {
	    Code.loadConst(0);
	    if (s.getExpr().struct.equals(Tab.charType)) Code.put(Code.bprint);
	    else Code.put(Code.print);
	}

	
	@Override
	public void visit(Statement_print2 s) {
	    Code.loadConst(s.getN2());
	    if(s.getExpr().struct.equals(Tab.charType)) Code.put(Code.bprint);
	    else Code.put(Code.print);
	}
	
	@Override
	public void visit(Statement_read statement_read) {
		if(statement_read.getDesignator().obj.getType().equals(Tab.charType))
			Code.put(Code.bread);
		else
			Code.put(Code.read);
		Code.store(statement_read.getDesignator().obj);
	}
	
	//Factor
	@Override
	public void visit(FactorBase_num factorBase_num) {
		Code.loadConst(factorBase_num.getN1());
	}
	
	@Override
	public void visit(FactorBase_char factorBase_char) {
		Code.loadConst(factorBase_char.getC1());
	}
	
	@Override
	public void visit(FactorBase_bool factorBase_bool) {
		Code.loadConst(factorBase_bool.getB1());
	}
	
	@Override
	public void visit(FactorBase_design node) {

	    if (node.getFactorCallOpt() instanceof FactorCallOpt_e) {
	        if ((node.getDesignator() instanceof Designator_len))
	        	return;
	        Code.load(node.getDesignator().obj);
	    }
	    if (node.getDesignator() instanceof Designator_var) {
	        String name = ((Designator_var)node.getDesignator()).getI1();

	        if ("ord".equals(name) || "chr".equals(name)) {
	            // argument je već generisan tokom obilaska ActPars 
	            return;
	        }

	        if ("len".equals(name)) {
	            Code.put(Code.arraylength);
	            return;
	        }
	    }
	}

	@Override
	public void visit(FactorBase_new factorBase_new) {
		Code.put(Code.newarray);
		if(factorBase_new.getType().struct.equals(Tab.intType))
			Code.put(0);
		else
			Code.put(1);
	}
	
	@Override
	public void visit(Factor factor) {
		if(factor.getUnaryExpr() instanceof UnaryExpr_minus)
			Code.put(Code.neg);
	}
	
	//Designator
	
	@Override
	public void visit(DesignatorArrayName designatorArrayName) {
		Code.load(designatorArrayName.obj);
	}
	
	@Override
	public void visit(DesignatorStatement_assign designatorStatement_assign) {
		Code.store(designatorStatement_assign.getDesignator().obj);
	}
	
	@Override
	public void visit(DesignatorStatement_inc designatorStatement_inc) {
		if(designatorStatement_inc.getDesignator().obj.getKind() == Obj.Elem)
			Code.put(Code.dup2);
		Code.load(designatorStatement_inc.getDesignator().obj);
		Code.loadConst(1);
		Code.put(Code.add);
		Code.store(designatorStatement_inc.getDesignator().obj);
	}
	
	@Override
	public void visit(DesignatorStatement_dec designatorStatement_dec) {
		if(designatorStatement_dec.getDesignator().obj.getKind() == Obj.Elem)
			Code.put(Code.dup2);
		Code.load(designatorStatement_dec.getDesignator().obj);
		Code.loadConst(1);
		Code.put(Code.sub);
		Code.store(designatorStatement_dec.getDesignator().obj);
	}
	
	@Override
	public void visit(Designator_len node) {
	    Code.load(node.obj);
	    Code.put(Code.arraylength);
	}
	
	@Override
	public void visit(AddExpr_more addExpr_more) {
		if(addExpr_more.getAddop() instanceof Addop_plus)
			Code.put(Code.add);
		else if(addExpr_more.getAddop() instanceof Addop_minus)
			Code.put(Code.sub);
	}
	
	@Override
	public void visit(MulopFactorList_mul mulopFactorList_mul) {
		if(mulopFactorList_mul.getMulop() instanceof Mulop_mul)
			Code.put(Code.mul);
		else if(mulopFactorList_mul.getMulop() instanceof Mulop_div)
			Code.put(Code.div);
		else if(mulopFactorList_mul.getMulop() instanceof Mulop_mod)
			Code.put(Code.rem);
	}
	
	@Override
	public void visit(CondFact_expr node) {
	    CondFactOpt opt = node.getCondFactOpt();

	    if (opt instanceof CondFactOpt_rel) {
	        Relop r = ((CondFactOpt_rel) opt).getRelop();
	        int op = relopToCode(r);

	        Code.putFalseJump(op, 0);
	        int fixFalse = Code.pc - 2;

	        Code.loadConst(1);
	        Code.putJump(0);
	        int fixEnd = Code.pc - 2;

	        Code.fixup(fixFalse);
	        Code.loadConst(0);

	        Code.fixup(fixEnd);
	    }
	}
	
	private int relopToCode(Relop r) {
	    if (r instanceof Relop_eq)  return Code.eq;
	    if (r instanceof Relop_neq) return Code.ne;
	    if (r instanceof Relop_gt)  return Code.gt;
	    if (r instanceof Relop_ge)  return Code.ge;
	    if (r instanceof Relop_lt)  return Code.lt;
	    if (r instanceof Relop_le)  return Code.le;
	    return Code.eq;
	}
	
	@Override
	public void visit(Expr_tern node) {
	    int fixEnd = ternEnd.pop();
	    Code.fixup(fixEnd);
	}
	
	@Override
	public void visit(TernQ node) {
	    Code.loadConst(0);
	    Code.putFalseJump(Code.ne, 0);
	    ternElse.push(Code.pc - 2);
	}
	
	@Override
	public void visit(TernColon node) {
	    Code.putJump(0);
	    ternEnd.push(Code.pc - 2); 
	    int fixElse = ternElse.pop();
	    Code.fixup(fixElse);
	}

}