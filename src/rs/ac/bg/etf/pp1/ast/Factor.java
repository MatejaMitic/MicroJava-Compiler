// generated with ast extension for cup
// version 0.8
// 17/1/2026 18:35:55


package rs.ac.bg.etf.pp1.ast;

public class Factor implements SyntaxNode {

    private SyntaxNode parent;
    private int line;
    public rs.etf.pp1.symboltable.concepts.Struct struct = null;

    private UnaryExpr UnaryExpr;
    private FactorBase FactorBase;

    public Factor (UnaryExpr UnaryExpr, FactorBase FactorBase) {
        this.UnaryExpr=UnaryExpr;
        if(UnaryExpr!=null) UnaryExpr.setParent(this);
        this.FactorBase=FactorBase;
        if(FactorBase!=null) FactorBase.setParent(this);
    }

    public UnaryExpr getUnaryExpr() {
        return UnaryExpr;
    }

    public void setUnaryExpr(UnaryExpr UnaryExpr) {
        this.UnaryExpr=UnaryExpr;
    }

    public FactorBase getFactorBase() {
        return FactorBase;
    }

    public void setFactorBase(FactorBase FactorBase) {
        this.FactorBase=FactorBase;
    }

    public SyntaxNode getParent() {
        return parent;
    }

    public void setParent(SyntaxNode parent) {
        this.parent=parent;
    }

    public int getLine() {
        return line;
    }

    public void setLine(int line) {
        this.line=line;
    }

    public void accept(Visitor visitor) {
        visitor.visit(this);
    }

    public void childrenAccept(Visitor visitor) {
        if(UnaryExpr!=null) UnaryExpr.accept(visitor);
        if(FactorBase!=null) FactorBase.accept(visitor);
    }

    public void traverseTopDown(Visitor visitor) {
        accept(visitor);
        if(UnaryExpr!=null) UnaryExpr.traverseTopDown(visitor);
        if(FactorBase!=null) FactorBase.traverseTopDown(visitor);
    }

    public void traverseBottomUp(Visitor visitor) {
        if(UnaryExpr!=null) UnaryExpr.traverseBottomUp(visitor);
        if(FactorBase!=null) FactorBase.traverseBottomUp(visitor);
        accept(visitor);
    }

    public String toString(String tab) {
        StringBuffer buffer=new StringBuffer();
        buffer.append(tab);
        buffer.append("Factor(\n");

        if(UnaryExpr!=null)
            buffer.append(UnaryExpr.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        if(FactorBase!=null)
            buffer.append(FactorBase.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        buffer.append(tab);
        buffer.append(") [Factor]");
        return buffer.toString();
    }
}
