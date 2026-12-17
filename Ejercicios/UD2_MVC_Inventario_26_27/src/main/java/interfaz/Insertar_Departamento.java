package interfaz;

import java.util.Scanner;

import dao.DaoDepartamento;
import jdbc.ConexionJdbc;
import pojos.Departamento;

public class Insertar_Departamento {

	public static void main(String[] args) {
		// TODO Auto-generated method stub
		
			ConexionJdbc conJdbc=null;
			Departamento dep=null;
			DaoDepartamento daoDepartamento=null;
			String nombre=null;	
			// TODO Auto-generated method stub	
			// Pedir datos de nuevo departamento al usuario
			Scanner tec=new Scanner(System.in);
			System.out.print("Nombre del departamento:");
			nombre=tec.nextLine();
			try {
				//Concetar con la BASE DE DATOS
				conJdbc=new ConexionJdbc("Configuracion/PropiedadesInventario");
				conJdbc.conectar();
								
				//Crear un Pojo departamento (d)con la informacion que nos da el 
				//usuario
				dep=new Departamento(null,nombre);
				
				// llamar al metodo dao grabar
				daoDepartamento=new DaoDepartamento();
				daoDepartamento.grabar(dep);	
				
				}catch (Exception e) {
					e.printStackTrace();
				}finally {
					conJdbc.desconectar();
				}
			}
	}


