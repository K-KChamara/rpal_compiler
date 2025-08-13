package csem;

import java.util.Stack;

import parser.ASTNode;
import parser.ASTNodeType;

public class Beta extends ASTNode {
  private Stack<ASTNode> thenContent;
  private Stack<ASTNode> elseContent;

  public Beta() {
    setType(ASTNodeType.BETA);
    thenContent = new Stack<ASTNode>();
    elseContent = new Stack<ASTNode>();
  }

  public Beta accept(NodeCopier nodeCopier) {
    return nodeCopier.copy(this);
  }

  public Stack<ASTNode> getThenContent() {
    return thenContent;
  }

  public Stack<ASTNode> getElseContent() {
    return elseContent;
  }

  public void setThenContent(Stack<ASTNode> thenContent) {
    this.thenContent = thenContent;
  }

  public void setElseContent(Stack<ASTNode> elseContent) {
    this.elseContent = elseContent;
  }

}
