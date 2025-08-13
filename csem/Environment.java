package csem;

import java.util.HashMap;
import java.util.Map;

import parser.ASTNode;

public class Environment {
  private Environment parent;
  private Map<String, ASTNode> nameValueMap;

  public Environment() {
    nameValueMap = new HashMap<String, ASTNode>();
  }

  public Environment getParent() {
    return parent;
  }

  public void setParent(Environment parent) {
    this.parent = parent;
  }

  /**
   * tries to locate the supplied key's binding in the inheritance
   * structure of this Environment's mappings, beginning with the Environment this
   * method is called on.
   */
  public ASTNode lookup(String key) {
    ASTNode retValue = null;
    Map<String, ASTNode> map = nameValueMap;

    retValue = map.get(key);

    if (retValue != null)
      return retValue.accept(new NodeCopier());

    if (parent != null)
      return parent.lookup(key);
    else
      return null;
  }

  public void addMapping(String key, ASTNode value) {
    nameValueMap.put(key, value);
  }
}
