package fr.em.gsbrh.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

import fr.em.gsbrh.service.*;

public class Database {
	protected  static Connection con=null;
	public static Connection  getInstance() {
		if (con==null)
		{
			try
			{
				Class.forName("com.mysql.jdbc.Driver");

				con=DriverManager.getConnection(Parametre.getUrlBd(),Parametre.getUserBd(),Parametre.getPwdBd());
			}
			catch (ClassNotFoundException e)
			{
				System.out.println(e.getMessage());
				System.out.println("échec driver");
			}
			catch (SQLException e)
			{
				System.out.println(e.getMessage());
				System.out.println("échec de connexion bd ");
			}
		}
		return con;
	}
	public static void close(){
		try { 
			con.close();
		}
		catch(Exception e) {e.printStackTrace();
		System.out.println("problème lors de la fermeture");}
	}
}