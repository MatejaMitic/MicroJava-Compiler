// generated with ast extension for cup
// version 0.8
// 17/1/2026 18:35:54


package rs.ac.bg.etf.pp1.ast;

public class FormParsMore_comma extends FormParsMore {

    private Type Type;
    private String I2;
    private FormParsBrackets FormParsBrackets;
    private FormParsMore FormParsMore;

    public FormParsMore_comma (Type Type, String I2, FormParsBrackets FormParsBrackets, FormParsMore FormParsMore) {
        this.Type=Type;
        if(Type!=null) Type.setParent(this);
        this.I2=I2;
        this.FormParsBrackets=FormParsBrackets;
        if(FormParsBrackets!=null) FormParsBrackets.setParent(this);
        this.FormParsMore=FormParsMore;
        if(FormParsMore!=null) FormParsMore.setParent(this);
    }

    public Type getType() {
        return Type;
    }

    public void setType(Type Type) {
        this.Type=Type;
    }

    public String getI2() {
        return I2;
    }

    public void setI2(String I2) {
        this.I2=I2;
    }

    public FormParsBrackets getFormParsBrackets() {
        return FormParsBrackets;
    }

    public void setFormParsBrackets(FormParsBrackets FormParsBrackets) {
        this.FormParsBrackets=FormParsBrackets;
    }

    public FormParsMore getFormParsMore() {
        return FormParsMore;
    }

    public void setFormParsMore(FormParsMore FormParsMore) {
        this.FormParsMore=FormParsMore;
    }

    public void accept(Visitor visitor) {
        visitor.visit(this);
    }

    public void childrenAccept(Visitor visitor) {
        if(Type!=null) Type.accept(visitor);
        if(FormParsBrackets!=null) FormParsBrackets.accept(visitor);
        if(FormParsMore!=null) FormParsMore.accept(visitor);
    }

    public void traverseTopDown(Visitor visitor) {
        accept(visitor);
        if(Type!=null) Type.traverseTopDown(visitor);
        if(FormParsBrackets!=null) FormParsBrackets.traverseTopDown(visitor);
        if(FormParsMore!=null) FormParsMore.traverseTopDown(visitor);
    }

    public void traverseBottomUp(Visitor visitor) {
        if(Type!=null) Type.traverseBottomUp(visitor);
        if(FormParsBrackets!=null) FormParsBrackets.traverseBottomUp(visitor);
        if(FormParsMore!=null) FormParsMore.traverseBottomUp(visitor);
        accept(visitor);
    }

    public String toString(String tab) {
        StringBuffer buffer=new StringBuffer();
        buffer.append(tab);
        buffer.append("FormParsMore_comma(\n");

        if(Type!=null)
            buffer.append(Type.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        buffer.append(" "+tab+I2);
        buffer.append("\n");

        if(FormParsBrackets!=null)
            buffer.append(FormParsBrackets.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        if(FormParsMore!=null)
            buffer.append(FormParsMore.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        buffer.append(tab);
        buffer.append(") [FormParsMore_comma]");
        return buffer.toString();
    }
}
