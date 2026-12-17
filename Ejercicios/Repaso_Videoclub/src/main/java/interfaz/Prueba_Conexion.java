package interfaz;

import jdbc.ConexionJdbc;

public class Prueba_Conexion {

	public static void main(String[] args) {
		// TODO Auto-generated method stub
		
		ConexionJdbc conJdbc = null;

		try {
			
			//Conectar con la base de datos
			conJdbc = new ConexionJdbc("Configuracion/PropiedadesVideoclub");
			conJdbc.conectar();
			System.out.println("Conectado");		
			
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			conJdbc.desconectar();
		}
		
	}

}
