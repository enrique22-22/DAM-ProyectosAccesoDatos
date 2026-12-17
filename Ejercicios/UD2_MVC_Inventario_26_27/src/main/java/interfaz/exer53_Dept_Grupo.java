package interfaz;

import java.util.Scanner;

import pojos.Departamento;
import dao.DaoDepartamento;
import dao.DaoUsuario;
import jdbc.ConexionJdbc;

public class exer53_Dept_Grupo {

	public static void main(String[] args) {
		ConexionJdbc conJdbc=null;
		String nombre_dg=null;
		DaoUsuario daoUsuario=null;
		Integer id_usuario=null;	
		// TODO Auto-generated method stub	
		// Pedir datos del id usuario
		Scanner tec=new Scanner(System.in);
		System.out.print("Id usuario:");
		id_usuario=tec.nextInt();	
		tec.nextLine();
		try {
		//Concetar con la BASE DE DATOS
		conJdbc=new ConexionJdbc("Configuracion/PropiedadesInventario");
		conJdbc.conectar();
		//Crear un Pojo departamento (d)con la informacion que nos da el 
		//usuario	
		daoUsuario=new DaoUsuario();
		nombre_dg=daoUsuario.buscar_dept_grup(id_usuario);
		if(nombre_dg!=null)
		{
			System.out.print("El usuario pertenece a "+ nombre_dg);
		}
		
		}catch (Exception e) {
			e.printStackTrace();
		}finally {
			conJdbc.desconectar();
		}

	}

}
