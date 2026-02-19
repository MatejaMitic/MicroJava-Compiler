// generated with ast extension for cup
// version 0.8
// 17/1/2026 18:35:54


package rs.ac.bg.etf.pp1.ast;

public class MethodVarDecList_var extends MethodVarDecList {

    private MethodVarDecList MethodVarDecList;
    private VarDecList VarDecList;

    public MethodVarDecList_var (MethodVarDecList MethodVarDecList, VarDecList VarDecList) {
        this.MethodVarDecList=MethodVarDecList;
        if(MethodVarDecList!=null) MethodVarDecList.setParent(this);
        this.VarDecList=VarDecList;
        if(VarDecList!=null) VarDecList.setParent(this);
    }

    public MethodVarDecList getMethodVarDecList() {
        return MethodVarDecList;
    }

    public void setMethodVarDecList(MethodVarDecList MethodVarDecList) {
        this.MethodVarDecList=MethodVarDecList;
    }

    public VarDecList getVarDecList() {
        return VarDecList;
    }

    public void setVarDecList(VarDecList VarDecList) {
        this.VarDecList=VarDecList;
    }

    public void accept(Visitor visitor) {
        visitor.visit(this);
    }

    public void childrenAccept(Visitor visitor) {
        if(MethodVarDecList!=null) MethodVarDecList.accept(visitor);
        if(VarDecList!=null) VarDecList.accept(visitor);
    }

    public void traverseTopDown(Visitor visitor) {
        accept(visitor);
        if(MethodVarDecList!=null) MethodVarDecList.traverseTopDown(visitor);
        if(VarDecList!=null) VarDecList.traverseTopDown(visitor);
    }

    public void traverseBottomUp(Visitor visitor) {
        if(MethodVarDecList!=null) MethodVarDecList.traverseBottomUp(visitor);
        if(VarDecList!=null) VarDecList.traverseBottomUp(visitor);
        accept(visitor);
    }

    public String toString(String tab) {
        StringBuffer buffer=new StringBuffer();
        buffer.append(tab);
        buffer.append("MethodVarDecList_var(\n");

        if(MethodVarDecList!=null)
            buffer.append(MethodVarDecList.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        if(VarDecList!=null)
            buffer.append(VarDecList.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        buffer.append(tab);
        buffer.append(") [MethodVarDecList_var]");
        return buffer.toString();
    }
}
