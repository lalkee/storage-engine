package com.milan.scan.predicate;

import com.milan.scan.Scan;
import com.milan.scan.constants.Constant;

public interface Expression {
  boolean isConstant();

  boolean isFieldName();

  Constant evaluate(Scan scan);
}
