package csem;

import java.util.ArrayList;
import java.util.List;
import java.util.Stack;

import parser.ASTNode;
import parser.ASTNodeType;

public class Delta extends ASTNode {
  private List<String> bindings;
  private Environment linkedEnv; // when this Delta was pushed onto the value stack, the circumstances were as
                                 // follows.
  private Stack<ASTNode> body;
  private int index;

  public Delta() {
    setType(ASTNodeType.DELTA);
    bindings = new ArrayList<String>();
  }

  public Delta accept(NodeCopier nodeCopier) {
    return nodeCopier.copy(this);
  }

  // utilised when a partial application is the result of the programme
  // evaluation.
  @Override
  public String getValue() {
    return "[lambda closure: " + bindings.get(0) + ": " + index + "]";
  }

  public List<String> getbindings() {
    return bindings;
  }

  public Stack<ASTNode> getBody() {
    return body;
  }

  public int getIndex() {
    return index;
  }

  public Environment getLinkedEnv() {
    return linkedEnv;
  }

  public void addbindings(String boundVar) {
    bindings.add(boundVar);
  }

  public void setbindings(List<String> bindings) {
    this.bindings = bindings;
  }

  public void setBody(Stack<ASTNode> body) {
    this.body = body;
  }

  public void setIndex(int index) {
    this.index = index;
  }

  public void setLinkedEnv(Environment linkedEnv) {
    this.linkedEnv = linkedEnv;
  }
}
