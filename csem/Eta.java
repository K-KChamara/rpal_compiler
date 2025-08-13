package csem;

import parser.ASTNode;
import parser.ASTNodeType;

public class Eta extends ASTNode {
  private Delta delta;

  public Eta() {
    setType(ASTNodeType.ETA);
  }

  // used if the program evaluation results in a partial application
  @Override
  public String getValue() {
    return "[eta closure: " + delta.getbindings().get(0) + ": " + delta.getIndex() + "]";
  }

  public Eta accept(NodeCopier nodeCopier) {
    return nodeCopier.copy(this);
  }

  public Delta getDelta() {
    return delta;
  }

  public void setDelta(Delta delta) {
    this.delta = delta;
  }

}
