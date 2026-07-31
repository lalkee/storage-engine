package com.milan.scan.constants;

public class IntConstant implements Constant {
  private Integer val;

  public IntConstant(int n) {
    val = n;
  }

  public int compareTo(Constant c) {
    IntConstant ic = (IntConstant) c;
    return val.compareTo(ic.val);
  }

  public int hashCode() {
    return val.hashCode();
  }

  public String toString() {
    return val.toString();
  }

  @Override
  public boolean equals(Object obj) {
    if (this == obj)
      return true;
    if (obj == null)
      return false;
    if (getClass() != obj.getClass())
      return false;
    IntConstant other = (IntConstant) obj;
    if (val == null) {
      if (other.val != null)
        return false;
    } else if (!val.equals(other.val))
      return false;
    return true;
  }

  @Override
  public Object asJavaVal() {
    return val;
  }
}
