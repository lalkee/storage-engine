package com.milan;

import com.milan.buffer.BufferMgr;
import com.milan.files.FileMgr;
import com.milan.interfaces.BufferMgrInterface;
import com.milan.interfaces.FileMgrInterface;
import com.milan.interfaces.LogMgrInterface;
import com.milan.log.LogMgr;
import com.milan.record.RecordFile;
import com.milan.record.Schema;
import com.milan.record.TableInfo;
import com.milan.scan.ProductScan;
import com.milan.scan.ProjectScan;
import com.milan.scan.SelectScan;
import java.util.Arrays;
import java.util.List;
import com.milan.scan.TableScan;
import com.milan.scan.constants.StringConstant;
import com.milan.scan.predicate.ConstantExpression;
import com.milan.scan.predicate.FieldNameExpression;
import com.milan.scan.predicate.Predicate;
import com.milan.scan.predicate.Term;
import com.milan.transaction.Transaction;
import com.milan.transaction.concurrency.ConcurrencyMgr;
import com.milan.transaction.recovery.RecoveryMgr;

public class UniversityDemo {
    public static void main(String[] args) {
        String dbName = "universitydb";
        FileMgrInterface fileMgr = new FileMgr(dbName);
        LogMgrInterface logMgr = new LogMgr(dbName + ".log", fileMgr);
        BufferMgrInterface bufferMgr = new BufferMgr(8, logMgr, fileMgr);
        
        Transaction tx = new Transaction(new RecoveryMgr(1, logMgr, bufferMgr), new ConcurrencyMgr(), bufferMgr, fileMgr);

        /*
        defining schemas (layouts) of tables, consisting of
        field names and max length of string fields
         */
        Schema studentSchema = new Schema();
        studentSchema.addIntField("student_id");
        studentSchema.addStringField("first_name", 20);
        TableInfo tiStudents = new TableInfo("students", studentSchema);
        
        Schema coursesSchema = new Schema();
        coursesSchema.addIntField("course_id_c");
        coursesSchema.addStringField("course_name", 30);
        TableInfo tiCourses = new TableInfo("courses", coursesSchema);
        
        Schema gradesSchema = new Schema();
        gradesSchema.addIntField("course_id_g");
        gradesSchema.addIntField("student_id_g");
        gradesSchema.addIntField("grade");
        TableInfo tiGrades = new TableInfo("grades", gradesSchema);
        
        RecordFile rfStudents = new RecordFile(tiStudents, tx);
        RecordFile rfCourses = new RecordFile(tiCourses, tx);
        RecordFile rfGrades = new RecordFile(tiGrades, tx);

        /*
       inserting data into tables
         */
        TableScan tsStudents = new TableScan(tiStudents, rfStudents);
        tsStudents.insert();
        tsStudents.setInt("student_id", 1);
        tsStudents.setString("first_name", "Milan");
        tsStudents.insert();
        tsStudents.setInt("student_id", 2);
        tsStudents.setString("first_name", "John");
        tsStudents.close();
        
        TableScan tsCourses = new TableScan(tiCourses, rfCourses);
        tsCourses.insert();
        tsCourses.setInt("course_id_c", 101);
        tsCourses.setString("course_name", "Programiranje 3");
        tsCourses.insert();
        tsCourses.setInt("course_id_c", 102);
        tsCourses.setString("course_name", "Neuronske mreže");
        tsCourses.close();
        
        TableScan tsGrades = new TableScan(tiGrades, rfGrades);
        tsGrades.insert();
        tsGrades.setInt("student_id_g", 1);
        tsGrades.setInt("course_id_g", 101);
        tsGrades.setInt("grade", 10);
        tsGrades.insert();
        tsGrades.setInt("student_id_g", 1);
        tsGrades.setInt("course_id_g", 102);
        tsGrades.setInt("grade", 8);
        tsGrades.insert();
        tsGrades.setInt("student_id_g", 2);
        tsGrades.setInt("course_id_g", 101);
        tsGrades.setInt("grade", 9);
        tsGrades.close();
        

        TableScan sScan = new TableScan(tiStudents, rfStudents);
        sScan.beforeFirst();
        TableScan gScan = new TableScan(tiGrades, rfGrades);
        gScan.beforeFirst();
        TableScan cScan = new TableScan(tiCourses, rfCourses);
        cScan.beforeFirst();
        
        /*
        ProductScan is cartesian product of two tables.
        than select scan is used to only keep rows where student_id and
        student_id_g is same (grades coresponding to specific student)
        New table is joined with courses table the same way.
         */
        ProductScan sgJoin = new ProductScan(sScan, gScan);
        Predicate p1 = new Predicate(new Term(new FieldNameExpression("student_id"), new FieldNameExpression("student_id_g")));
        SelectScan sel1 = new SelectScan(sgJoin, p1);
        
        ProductScan sgcJoin = new ProductScan(sel1, cScan);
        Predicate p2 = new Predicate(new Term(new FieldNameExpression("course_id_c"), new FieldNameExpression("course_id_g")));
        SelectScan sel2 = new SelectScan(sgcJoin, p2);

        // only students named Milan
        Predicate p3 = new Predicate(new Term(new FieldNameExpression("first_name"), new ConstantExpression(new StringConstant("Milan"))));
        SelectScan finalScan = new SelectScan(sel2, p3);

        // keep only these two fields
        List<String> fieldList = Arrays.asList("course_name", "grade");
        ProjectScan projectedScan = new ProjectScan(finalScan, fieldList);

        System.out.println("Grades for Milan:");
        projectedScan.beforeFirst();
        while (projectedScan.next()) {
            System.out.println("  Course: " + projectedScan.getString("course_name") + ", Grade: " + projectedScan.getInt("grade"));
        }
        projectedScan.close();
        tx.commit();

        /*
        Output:
        Grades for Milan:
        Course: Programiranje 3, Grade: 10
        Course: Neuronske mreže, Grade: 8
        */
    }
}
