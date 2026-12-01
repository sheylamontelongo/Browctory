package application.modelo;

import application.modelo.ConexionBD;

public class Conexion_SQL extends ConexionBD {

	public Conexion_SQL(String servidor, String baseDatos, String usuario, String password) {
		super(servidor,baseDatos,usuario,password);
		// TODO Auto-generated constructor stub
	}
@Override
	protected String construirURL( String servidor, String baseDatos) {
	System.out.println("jdbc:sqlserver://" + servidor + ";databaseName=" + baseDatos);
	 return "jdbc:sqlserver://" + servidor + ";databaseName=" + baseDatos;
	}

}
