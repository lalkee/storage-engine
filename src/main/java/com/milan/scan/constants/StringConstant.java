package com.milan.scan.constants;

public class StringConstant implements Constant {
  private String val;

  public StringConstant(String s) {
    val = s;
  }

  @Override
  public int compareTo(Constant c) {
    StringConstant sc = (StringConstant) c;
    return val.compareTo(sc.val);
  }

  @Override
  public int hashCode() {
    return val.hashCode();
  }

  @Override
  public boolean equals(Object obj) {
    if (this == obj)
      return true;
    if (obj == null)
      return false;
    if (getClass() != obj.getClass())
      return false;
    StringConstant other = (StringConstant) obj;
    if (val == null) {
      if (other.val != null)
        return false;
    } else if (!val.equals(other.val))
      return false;
    return true;
  }

  public String toString() {
    return val;
  }

  @Override
  public Object asJavaVal() {
    return val;
  }
}
