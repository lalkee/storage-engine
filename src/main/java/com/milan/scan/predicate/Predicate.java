package com.milan.scan.predicate;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import com.milan.scan.Scan;

//combination of terms
public class Predicate {
  private List<Term> terms = new ArrayList<>();

  public Predicate() {
  }

  public Predicate(Term term) {
    terms.add(term);
  }

  public void conjoinWith(Predicate pred) {
    terms.addAll(pred.terms);
  }

  public boolean isSatisfied(Scan scan) {
    for (Term term : terms) {
      if (!term.isSatisfied(scan))
        return false;
    }
    return true;
  }

  @Override
  public String toString() {
    Iterator<Term> iter = terms.iterator();
    if (!iter.hasNext())
      return "";
    String result = iter.next().toString();
    while (iter.hasNext())
      result += " and " + iter.next().toString();
    return result;
  }
}
