package com.milan.scan.predicate;

import com.milan.scan.Scan;
import com.milan.scan.constants.Constant;

public class ConstantExpression implements Expression {
  private Constant constant;

  public ConstantExpression(Constant constant) {
    this.constant = constant;
  }

  @Override
  public boolean isConstant() {
    return true;
  }

  @Override
  public boolean isFieldName() {
    return false;
  }

  @Override
  public Constant evaluate(Scan scan) {
    return constant;
  }

    @Override
  public String toString() {
    return constant.toString();
  }

}
