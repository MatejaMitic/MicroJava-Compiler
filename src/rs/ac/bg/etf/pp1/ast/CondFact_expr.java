// generated with ast extension for cup
// version 0.8
// 17/1/2026 18:35:55


package rs.ac.bg.etf.pp1.ast;

public class CondFact_expr extends CondFact {

    private AddExpr AddExpr;
    private CondFactOpt CondFactOpt;

    public CondFact_expr (AddExpr AddExpr, CondFactOpt CondFactOpt) {
        this.AddExpr=AddExpr;
        if(AddExpr!=null) AddExpr.setParent(this);
        this.CondFactOpt=CondFactOpt;
        if(CondFactOpt!=null) CondFactOpt.setParent(this);
    }

    public AddExpr getAddExpr() {
        return AddExpr;
    }

    public void setAddExpr(AddExpr AddExpr) {
        this.AddExpr=AddExpr;
    }

    public CondFactOpt getCondFactOpt() {
        return CondFactOpt;
    }

    public void setCondFactOpt(CondFactOpt CondFactOpt) {
        this.CondFactOpt=CondFactOpt;
    }

    public void accept(Visitor visitor) {
        visitor.visit(this);
    }

    public void childrenAccept(Visitor visitor) {
        if(AddExpr!=null) AddExpr.accept(visitor);
        if(CondFactOpt!=null) CondFactOpt.accept(visitor);
    }

    public void traverseTopDown(Visitor visitor) {
        accept(visitor);
        if(AddExpr!=null) AddExpr.traverseTopDown(visitor);
        if(CondFactOpt!=null) CondFactOpt.traverseTopDown(visitor);
    }

    public void traverseBottomUp(Visitor visitor) {
        if(AddExpr!=null) AddExpr.traverseBottomUp(visitor);
        if(CondFactOpt!=null) CondFactOpt.traverseBottomUp(visitor);
        accept(visitor);
    }

    public String toString(String tab) {
        StringBuffer buffer=new StringBuffer();
        buffer.append(tab);
        buffer.append("CondFact_expr(\n");

        if(AddExpr!=null)
            buffer.append(AddExpr.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        if(CondFactOpt!=null)
            buffer.append(CondFactOpt.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        buffer.append(tab);
        buffer.append(") [CondFact_expr]");
        return buffer.toString();
    }
}
