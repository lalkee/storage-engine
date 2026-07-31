package com.milan.scan.predicate;

import com.milan.scan.Scan;
import com.milan.scan.constants.Constant;

//comparison between two expressions
public class Term {
  private Expression leftEx, rightEx;

  public Term(Expression leftEx, Expression rightEx) {
    this.leftEx = leftEx;
    this.rightEx = rightEx;
  }

  public boolean isSatisfied(Scan scan) {
    Constant leftVal = leftEx.evaluate(scan);
    Constant rightVal = rightEx.evaluate(scan);
    return rightVal.equals(leftVal);
  }

  @Override
  public String toString() {
    return "Term [leftEx=" + leftEx + ", rightEx=" + rightEx + "]";
  }
}
