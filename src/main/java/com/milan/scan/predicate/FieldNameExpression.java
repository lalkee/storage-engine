package com.milan.scan.predicate;

import com.milan.scan.Scan;
import com.milan.scan.constants.Constant;

public class FieldNameExpression implements Expression {
  private String fieldName;

  public FieldNameExpression(String fieldName) {
    this.fieldName = fieldName;
  }

  @Override
  public boolean isConstant() {
    return false;
  }

  @Override
  public boolean isFieldName() {
    return true;
  }

  @Override
  public Constant evaluate(Scan scan) {
    return scan.getVal(fieldName);
  }

  @Override
  public String toString() {
    return fieldName;
  }

}
