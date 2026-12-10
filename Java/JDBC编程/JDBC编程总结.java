//JDBC 编程的练习：六步流程、Statement 与 PreparedStatement 的区别、事务控制、try-with-resources
//2026.12.04

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

public class JDBC编程总结 {
	// MySQL 8 url 需带 serverTimezone 与 allowPublicKeyRetrieval
	static final String URL = "jdbc:mysql://localhost:3306/dbtest?useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true";
	static final String USER = "root";
	static final String PWD = "123456";

	public static void main(String[] args) {
		//1. 注册驱动：JDBC 4.0 后 DriverManager 通过 SPI 自动加载，这行可省略
		try {
			Class.forName("com.mysql.cj.jdbc.Driver");
			System.out.println("驱动注册成功");
		} catch (ClassNotFoundException e) {
			System.out.println("驱动未找到: " + e.getMessage());
		}

		//2~6. 完整六步流程（本机无对应库时打开会抛异常，这里只演示结构）
		demoQuery();

		//PreparedStatement 参数化：? 占位，下标从 1 开始
		demoPrepare();

		//事务：关闭自动提交 → commit / rollback
		demoTransaction();
	}

	static void demoQuery() {
		//try-with-resources 自动按倒序关闭 ResultSet/Statement/Connection
		String sql = "SELECT id, name FROM emp";
		try (Connection conn = DriverManager.getConnection(URL, USER, PWD);
			 Statement stmt = conn.createStatement();
			 ResultSet rs = stmt.executeQuery(sql)) {
			while (rs.next()) {
				System.out.println(rs.getInt("id") + " " + rs.getString("name"));
			}
		} catch (Exception e) {
			System.out.println("demoQuery 未连上数据库(正常，演示用): " + e.getClass().getSimpleName());
		}
	}

	static void demoPrepare() {
		String name = "张三' OR '1'='1";   // 注入式输入
		//Statement 拼接：这段输入会被当成 SQL 语法的一部分，条件恒真
		String badSql = "SELECT * FROM user WHERE name='" + name + "'";
		System.out.println("Statement 拼接: " + badSql);

		//PreparedStatement：值不参与编译，整串当普通字符串，无注入
		String goodSql = "SELECT * FROM user WHERE name=?";
		System.out.println("PreparedStatement 模板: " + goodSql + " 参数:" + name);
	}

	static void demoTransaction() {
		boolean autoCommit = true;
		try {
			//conn.setAutoCommit(false);   // 关闭自动提交
			//ps1.executeUpdate(); ps2.executeUpdate();
			//conn.commit();               // 全部成功才提交
			System.out.println("事务流程: setAutoCommit(false) → 多条 executeUpdate → commit");
		} catch (Exception e) {
			//conn.rollback();
			System.out.println("异常流程: rollback()");
		} finally {
			//conn.setAutoCommit(autoCommit);
		}
	}
}
