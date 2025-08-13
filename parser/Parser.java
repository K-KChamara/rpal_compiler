package parser;

import java.util.Stack;

import scanner.Scanner;
import scanner.Token;
import scanner.TokenType;

/**
 * RPAL-compliant recursive descent parser for phrase structure.
 * In this course, all of the labor-intensive work is completed.
 * All of the clauses in the phase structure language receive input from the
 * scanner.
 * the process of building an abstract syntax tree.
 */
public class Parser {
  private Scanner s;
  private Token currentToken;
  Stack<ASTNode> stack;

  public Parser(Scanner s) {
    this.s = s;
    stack = new Stack<ASTNode>();
  }

  public AST buildAST() {
    startParse();
    return new AST(stack.pop());
  }

  public void startParse() {
    readNT();
    procE();

  }

  private void readNT() {
    do {
      currentToken = s.readNextToken();
    } while (isCurrentTokenType(TokenType.DELETE));
    if (null != currentToken) {
      if (currentToken.getType() == TokenType.IDENTIFIER) {
        createTerminalASTNode(ASTNodeType.IDENTIFIER, currentToken.getValue());
      } else if (currentToken.getType() == TokenType.INTEGER) {
        createTerminalASTNode(ASTNodeType.INTEGER, currentToken.getValue());
      } else if (currentToken.getType() == TokenType.STRING) {
        createTerminalASTNode(ASTNodeType.STRING, currentToken.getValue());
      }
    }
  }

  private boolean isCurrentToken(TokenType type, String value) {
    if (currentToken == null)
      return false;
    if (currentToken.getType() != type || !currentToken.getValue().equals(value))
      return false;
    return true;
  }

  private boolean isCurrentTokenType(TokenType type) {
    if (currentToken == null)
      return false;
    if (currentToken.getType() == type)
      return true;
    return false;
  }

  // Building an N-ary AST node.

  private void buildNAryASTNode(ASTNodeType type, int ariness) {
    ASTNode node = new ASTNode();
    node.setType(type);
    while (ariness > 0) {
      ASTNode child = stack.pop();
      if (node.getChild() != null)
        child.setSibling(node.getChild());
      node.setChild(child);
      ariness--;
    }
    stack.push(node);
  }

  private void createTerminalASTNode(ASTNodeType type, String value) {
    ASTNode node = new ASTNode();
    node.setType(type);
    node.setValue(value);
    stack.push(node);
  }

  /*
   * E-> 'let' D 'in' E => 'let'
   * -> 'fn' Vb+ '.' E => 'lambda'
   * -> Ew;
   */
  private void procE() {
    if (isCurrentToken(TokenType.RESERVED, "let")) {
      readNT();
      procD();
      readNT();
      procE(); // extra readNT in procE()
      buildNAryASTNode(ASTNodeType.LET, 2);
    } else if (isCurrentToken(TokenType.RESERVED, "fn")) {
      int treesToPop = 0;

      readNT();
      while (isCurrentTokenType(TokenType.IDENTIFIER) || isCurrentTokenType(TokenType.L_PAREN)) {
        procVB();
        treesToPop++;
      }

      readNT();
      procE();

      buildNAryASTNode(ASTNodeType.LAMBDA, treesToPop + 1);
    } else
      procEW();
  }

  /*
   * Ew -> T 'where' Dr => 'where'
   * -> T;
   */
  private void procEW() {
    procT();
    if (isCurrentToken(TokenType.RESERVED, "where")) {
      readNT();
      procDR();
      buildNAryASTNode(ASTNodeType.WHERE, 2);
    }
  }

  /*
   * T -> Ta ( ',' Ta )+ => 'tau'
   * -> Ta;
   */
  private void procT() {
    procTA();
    int treesToPop = 0;
    while (isCurrentToken(TokenType.OPERATOR, ",")) {
      readNT();
      procTA();
      treesToPop++;
    }
    if (treesToPop > 0)
      buildNAryASTNode(ASTNodeType.TAU, treesToPop + 1);
  }

  /*
   * Ta -> Ta 'aug' Tc => 'aug'
   * -> Tc;
   * 
   */
  private void procTA() {
    procTC();
    while (isCurrentToken(TokenType.RESERVED, "aug")) {
      readNT();
      procTC();
      buildNAryASTNode(ASTNodeType.AUG, 2);
    }
  }

  /*
   * Tc -> B '->' Tc '|' Tc => '->'
   * -> B;
   * 
   */
  private void procTC() {
    procB();
    if (isCurrentToken(TokenType.OPERATOR, "->")) {
      readNT();
      procTC();
      readNT();
      procTC();
      buildNAryASTNode(ASTNodeType.CONDITIONAL, 3);
    }
  }

  /*
   * B -> B 'or' Bt => 'or'
   * -> Bt;
   */
  private void procB() {
    procBT();
    while (isCurrentToken(TokenType.RESERVED, "or")) {
      readNT();
      procBT();
      buildNAryASTNode(ASTNodeType.OR, 2);
    }
  }

  /*
   * Bt -> Bs '&' Bt => '&'
   * -> Bs;
   */
  private void procBT() {
    procBS();
    while (isCurrentToken(TokenType.OPERATOR, "&")) {
      readNT();
      procBS();
      buildNAryASTNode(ASTNodeType.AND, 2);
    }
  }

  /*
   * Bs -> 'not Bp => 'not'
   * -> Bp;
   */
  private void procBS() {
    if (isCurrentToken(TokenType.RESERVED, "not")) {
      readNT();
      procBP();
      buildNAryASTNode(ASTNodeType.NOT, 1);
    } else
      procBP();
  }

  /*
   * Bp -> A ('gr' | '>' ) A => 'gr'
   * -> A ('ge' | '>=' ) A => 'ge'
   * -> A ('ls' | '<' ) A => 'ge'
   * -> A ('le' | '<=' ) A => 'ge'
   * -> A 'eq' A => 'eq'
   * -> A 'ne' A => 'ne'
   * -> A;
   */
  private void procBP() {
    procA();
    if (isCurrentToken(TokenType.RESERVED, "gr") || isCurrentToken(TokenType.OPERATOR, ">")) {
      readNT();
      procA();
      buildNAryASTNode(ASTNodeType.GR, 2);
    } else if (isCurrentToken(TokenType.RESERVED, "ge") || isCurrentToken(TokenType.OPERATOR, ">=")) {
      readNT();
      procA();
      buildNAryASTNode(ASTNodeType.GE, 2);
    } else if (isCurrentToken(TokenType.RESERVED, "ls") || isCurrentToken(TokenType.OPERATOR, "<")) {
      readNT();
      procA();
      buildNAryASTNode(ASTNodeType.LS, 2);
    } else if (isCurrentToken(TokenType.RESERVED, "le") || isCurrentToken(TokenType.OPERATOR, "<=")) {
      readNT();
      procA();
      buildNAryASTNode(ASTNodeType.LE, 2);
    } else if (isCurrentToken(TokenType.RESERVED, "eq")) {
      readNT();
      procA();
      buildNAryASTNode(ASTNodeType.EQ, 2);
    } else if (isCurrentToken(TokenType.RESERVED, "ne")) {
      readNT();
      procA();
      buildNAryASTNode(ASTNodeType.NE, 2);
    }
  }

  /*
   * A -> A '+' At => '+'
   * -> A '-' At => '-'
   * -> '+' At
   * -> '-' At => 'neg'
   * -> At;
   */
  private void procA() {
    if (isCurrentToken(TokenType.OPERATOR, "+")) {
      readNT();
      procAT();
    } else if (isCurrentToken(TokenType.OPERATOR, "-")) {
      readNT();
      procAT();
      buildNAryASTNode(ASTNodeType.NEG, 1);
    } else
      procAT();

    boolean plus = true;
    while (isCurrentToken(TokenType.OPERATOR, "+") || isCurrentToken(TokenType.OPERATOR, "-")) {
      if (currentToken.getValue().equals("+"))
        plus = true;
      else if (currentToken.getValue().equals("-"))
        plus = false;
      readNT();
      procAT();
      if (plus)
        buildNAryASTNode(ASTNodeType.PLUS, 2);
      else
        buildNAryASTNode(ASTNodeType.MINUS, 2);
    }
  }

  /*
   * At -> At '*' Af => '*'
   * -> At '/' Af => '/'
   * -> Af;
   */
  private void procAT() {
    procAF();
    boolean mult = true;
    while (isCurrentToken(TokenType.OPERATOR, "*") || isCurrentToken(TokenType.OPERATOR, "/")) {
      if (currentToken.getValue().equals("*"))
        mult = true;
      else if (currentToken.getValue().equals("/"))
        mult = false;
      readNT();
      procAF();
      if (mult)
        buildNAryASTNode(ASTNodeType.MULT, 2);
      else
        buildNAryASTNode(ASTNodeType.DIV, 2);
    }
  }

  /*
   * Af -> Ap '**' Af => '**'
   * -> Ap;
   */
  private void procAF() {
    procAP();
    if (isCurrentToken(TokenType.OPERATOR, "**")) {
      readNT();
      procAF();
      buildNAryASTNode(ASTNodeType.EXP, 2);
    }
  }

  /*
   * Ap -> Ap '@' '&lt;IDENTIFIER&gt;' R => '@'
   * -> R;
   */
  private void procAP() {
    procR();
    while (isCurrentToken(TokenType.OPERATOR, "@")) {
      readNT();
      readNT();
      procR();
      buildNAryASTNode(ASTNodeType.AT, 3);
    }
  }

  /*
   * R -> R Rn => 'gamma'
   * -> Rn;
   */
  private void procR() {
    procRN();
    readNT();
    while (isCurrentTokenType(TokenType.INTEGER) ||
        isCurrentTokenType(TokenType.STRING) ||
        isCurrentTokenType(TokenType.IDENTIFIER) ||
        isCurrentToken(TokenType.RESERVED, "true") ||
        isCurrentToken(TokenType.RESERVED, "false") ||
        isCurrentToken(TokenType.RESERVED, "nil") ||
        isCurrentToken(TokenType.RESERVED, "dummy") ||
        isCurrentTokenType(TokenType.L_PAREN)) {
      procRN();
      // procRN() has no additional readNT. This is crucial because currentToken will
      // be pushed
      // onto the stack if we perform an additional readNT in procRN and it happens to
      // be an INTEGER, IDENTIFIER,
      // or STRING. Therefore, the GAMMA node that we construct will contain the
      // incorrect children.
      // There are workarounds, such as keeping the additional readNT in procRN() and
      // determining here whether the
      // most recent token read is an INTEGER, IDENTIFIER, or STRING and, if so,
      // popping it, calling buildNAryASTNode, and pushing it once more.
      // This alternative appeals to me as being cleaner.
      buildNAryASTNode(ASTNodeType.GAMMA, 2);
      readNT();
    }
  }

  /*
   * 
   * Rn-> '&lt;IDENTIFIER&gt;'
   * -> '&lt;INTEGER&gt;'
   * -> '&lt;STRING&gt;'
   * -> 'true' => 'true'
   * -> 'false' => 'false'
   * -> 'nil' => 'nil'
   * -> '(' E ')'
   * -> 'dummy' => 'dummy'
   */
  private void procRN() {
    if (isCurrentTokenType(TokenType.IDENTIFIER) ||
        isCurrentTokenType(TokenType.INTEGER) ||
        isCurrentTokenType(TokenType.STRING)) {
    } else if (isCurrentToken(TokenType.RESERVED, "true")) {
      createTerminalASTNode(ASTNodeType.TRUE, "true");
    } else if (isCurrentToken(TokenType.RESERVED, "false")) {
      createTerminalASTNode(ASTNodeType.FALSE, "false");
    } else if (isCurrentToken(TokenType.RESERVED, "nil")) {
      createTerminalASTNode(ASTNodeType.NIL, "nil");
    } else if (isCurrentTokenType(TokenType.L_PAREN)) {
      readNT();
      procE();
    } else if (isCurrentToken(TokenType.RESERVED, "dummy")) {
      createTerminalASTNode(ASTNodeType.DUMMY, "dummy");
    }
  }

  /*
   * D -> Da 'within' D => 'within'
   * -> Da;
   */
  private void procD() {
    procDA();
    if (isCurrentToken(TokenType.RESERVED, "within")) {
      readNT();
      procD();
      buildNAryASTNode(ASTNodeType.WITHIN, 2);
    }
  }

  /*
   * Da -> Dr ('and' Dr)+ => 'and'
   * -> Dr;
   */
  private void procDA() {
    procDR();
    int treesToPop = 0;
    while (isCurrentToken(TokenType.RESERVED, "and")) {
      readNT();
      procDR();
      treesToPop++;
    }
    if (treesToPop > 0)
      buildNAryASTNode(ASTNodeType.SIMULTDEF, treesToPop + 1);
  }

  /*
   * Dr -> 'rec' Db => 'rec'
   * -> Db;
   */
  private void procDR() {
    if (isCurrentToken(TokenType.RESERVED, "rec")) {
      readNT();
      procDB();
      buildNAryASTNode(ASTNodeType.REC, 1);
    } else {
      procDB();
    }
  }

  /*
   * Db -> Vl '=' E => '='
   * -> '&lt;IDENTIFIER&gt;' Vb+ '=' E => 'fcn_form'
   * -> '(' D ')';
   * 
   */
  private void procDB() {
    if (isCurrentTokenType(TokenType.L_PAREN)) {
      procD();
      readNT();
      readNT();
    } else if (isCurrentTokenType(TokenType.IDENTIFIER)) {
      readNT();
      if (isCurrentToken(TokenType.OPERATOR, ",")) {
        readNT();
        procVL(); // ProcVB() includes an additional readNT, and VL builds COMMA nodes for all
                  // tokens besides the ones we just read (the first identifier and the comma
                  // following it). The top of the tree that VL just constructed must be removed
                  // and placed beneath a comma node with the identifier that it overlooked.
        readNT();
        procE();
        buildNAryASTNode(ASTNodeType.EQUAL, 2);
      } else {
        if (isCurrentToken(TokenType.OPERATOR, "=")) {
          readNT();
          procE();
          buildNAryASTNode(ASTNodeType.EQUAL, 2);
        } else {
          int treesToPop = 0;

          while (isCurrentTokenType(TokenType.IDENTIFIER) || isCurrentTokenType(TokenType.L_PAREN)) {
            procVB();
            treesToPop++;
          }

          readNT();
          procE();

          buildNAryASTNode(ASTNodeType.FCNFORM, treesToPop + 2);
        }
      }
    }
  }

  /*
   * Vb -> '&lt;IDENTIFIER&gt;'
   * -> '(' Vl ')'
   * -> '(' ')' => '()'
   * 
   */
  private void procVB() {
    if (isCurrentTokenType(TokenType.IDENTIFIER)) {
      readNT();
    } else if (isCurrentTokenType(TokenType.L_PAREN)) {
      readNT();
      if (isCurrentTokenType(TokenType.R_PAREN)) {
        createTerminalASTNode(ASTNodeType.PAREN, "");
        readNT();
      } else {
        procVL();
        readNT();
      }
    }
  }

  /*
   * Vl -> '&lt;IDENTIFIER&gt;' list ',' => ','?;
   */
  private void procVL() {
    readNT();
    int treesToPop = 0;
    while (isCurrentToken(TokenType.OPERATOR, ",")) {
      readNT();
      readNT();
      treesToPop++;
    }
    if (treesToPop > 0)
      buildNAryASTNode(ASTNodeType.COMMA, treesToPop + 1);

  }

}
