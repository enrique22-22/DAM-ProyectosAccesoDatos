package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import excepciones.BusinessException;
import jdbc.ConexionJdbc;
import pojos.Libro;

// [SI EN EL .SQL LA PK ES INT AUTO_INCREMENT]: cambia String por Integer -> extends DaoGenerico<Entidad, Integer>
// [SI ES TABLA FIJA DE SOLO LECTURA (ej. TipoUsuario)]: NO sobrescribas grabar/actualizar/borrar y pon constantes public final static Integer
public class DaoLibro extends DaoGenerico<Libro, String> {

	/* =====================================================================
	   SI EL ENUNCIADO DICE: "Dar de alta / insertar / grabar / registrar un nuevo..."
	   - E (Entradas): un POJO con los datos pedidos al usuario.
	   - R (Reglas):
	       * "PK obligatoria / no repetida" -> comprobar buscarPorId en la interfaz.
	       * "el estado inicial será X" -> fijarlo aquí en el INSERT (NO pedirlo).
	       * "la fecha de alta es la actual" -> fijar now() o curdate().
	       * "un A debe tener X y no Y" -> método privado comprobarTipo() antes del INSERT.
	   - S (Salida): void (si es AUTO_INCREMENT, rellena la PK en el propio objeto con getGeneratedKeys()).
	   ===================================================================== */
	@Override
	public void grabar(Libro l) throws BusinessException {
		Connection con = ConexionJdbc.getConnection();
		PreparedStatement pstm = null;
		String sql;
		
		// [SI ES AUTO_INCREMENT]: quita la columna PK del INSERT y añade Statement.RETURN_GENERATED_KEYS
		sql = "INSERT INTO libro (isbn, titulo, autor, numPaginas, fechaAlta) VALUES(?, ?, ?, ?, ?)";
		try {
			pstm = con.prepareStatement(sql);
			// [SI DICE "su estado inicial será 'operativo'"]: pstm.setString(idx, "operativo");
			pstm.setString(1, l.getIsbn());
			pstm.setString(2, l.getTitulo());
			pstm.setString(3, l.getAutor());
			// [SI DICE "campo numérico opcional" o en el .SQL admite NULL]: usar setObject (nunca setInt directo)
			pstm.setObject(4, l.getNumPaginas());
			//pstm.setBigDecimal(6, l.getPrecio());
			
			// [SI EN EL .SQL LA COLUMNA ES DATETIME]:
			pstm.setTimestamp(5, l.getFechaAlta() == null ? null : Timestamp.valueOf(l.getFechaAlta()));
			// pstm.setDate(5, l.getFechaAlta() == null ? null : Date.valueOf(l.getFechaAlta())); // [SI ES DATE con LocalDate]
			// pstm.setDate(5, l.getFechaAlta() == null ? null : new java.sql.Date(l.getFechaAlta().getTime())); // [SI ES DATE antiguo java.util.Date]
			pstm.executeUpdate();
			// [SI ES AUTO_INCREMENT]: rs = pstm.getGeneratedKeys(); if (rs.next()) l.setId(rs.getInt(1)); (y cerrar rs en finally)
		} catch (SQLException e) {
			e.printStackTrace();
			throw new BusinessException("Error al insertar");
		} finally {
			ConexionJdbc.cerrar(pstm);
		}
	}
	
	/* =====================================================================
	   SI EL ENUNCIADO DICE: "Modificar / actualizar los datos de..."
	   - E (Entradas): POJO con los nuevos valores (y la PK para el WHERE).
	   - R (Reglas):
	       * "puede pasar de A a B pero NO a C" -> SELECT estado previo antes del UPDATE.
	       * "si cambia de tipo, poner campo X a null" -> setObject(idx, null) / setNull(idx, Types.INTEGER).
	       * "actualizar todos los que tengan X" -> quitar ID del WHERE y usar WHERE campo IS NOT NULL (devolver int).
	   - S (Salida): void (o int si pide mostrar cuántas filas se han actualizado).
	   ===================================================================== */
	@Override
	public void actualizar(Libro l) throws BusinessException {
		Connection con = ConexionJdbc.getConnection();
		PreparedStatement pstm = null;
		try {
			// [SI DICE "actualizar todos los que tengan fechaBaja"]: UPDATE tabla SET estado='retirado' WHERE fechaBaja IS NOT NULL AND estado<>'retirado'
			String sql = "UPDATE libro SET titulo=?, autor=?, numPaginas=?, fechaAlta=? "
					+ "WHERE isbn=?";
			pstm = con.prepareStatement(sql);
			pstm.setString(1, l.getTitulo());
			pstm.setString(2, l.getAutor());
			pstm.setObject(3, l.getNumPaginas());
			// pstm.setBigDecimal(6, l.getPrecio());
			
			pstm.setTimestamp(4, l.getFechaAlta() == null ? null : Timestamp.valueOf(l.getFechaAlta()));
			// pstm.setTimestamp(4, l.getFechaAlta() == null ? null : Timestamp.valueOf(l.getFechaAlta())); // Actual (LocalDateTime)
			// pstm.setDate(4, l.getFechaAlta() == null ? null : Date.valueOf(l.getFechaAlta())); // Si fechaAlta es LocalDate (DATE)
			// pstm.setDate(4, l.getFechaAlta() == null ? null : new java.sql.Date(l.getFechaAlta().getTime())); // Si es java.util.Date
			pstm.setString(5, l.getIsbn());
			// [SI DICE "avisar si el registro a modificar no existe"]: if (pstm.executeUpdate() == 0) throw new BusinessException("Elemento no encontrado");
			pstm.executeUpdate();
		} catch (SQLException e) {
			e.printStackTrace();
			throw new BusinessException("Error al actualizar");
		} finally {
			ConexionJdbc.cerrar(pstm);
		}
	}
	
	@Override
	public void borrar(Libro l) throws BusinessException {
		borrar(l.getIsbn());
	}
	
	/* =====================================================================
	   SI EL ENUNCIADO DICE: "Eliminar / borrar definitivamente..." -> DELETE
	   [OJO TRAMPA]: si dice "dar de baja / retirar / cancelar" SIN borrar la fila,
	   NO uses DELETE; haz un UPDATE poniendo estado='retirado', fechaBaja=curdate() y usuarioBaja=?
	   ===================================================================== */
	@Override
	public void borrar(String id) throws BusinessException {
		Connection con = ConexionJdbc.getConnection();
		PreparedStatement pstm = null;
		try {
			String sql = "DELETE FROM libro WHERE isbn=?";
			pstm = con.prepareStatement(sql);
			pstm.setString(1, id);
			// [SI DICE "avisar si no existía"]: if (pstm.executeUpdate() == 0) throw new BusinessException("Elemento no encontrado");
			pstm.executeUpdate();
		} catch (SQLException e) {
			e.printStackTrace();
			throw new BusinessException("Error al eliminar");
		} finally {
			ConexionJdbc.cerrar(pstm);
		}
	}
	
	/* =====================================================================
	   SI EL ENUNCIADO DICE: "Dado su ID/código/ISBN..." / "Comprobar si existe..." / "Mostrar datos de un..."
	   - E (Entradas): la clave primaria (o un String nombre si pide "introduciendo el nombre de...").
	   - R (Reglas):
	       * Singular ("un", "el", "su ID") -> usar if (no while).
	       * Si dice "introduciendo usuario y contraseña" -> WHERE username=? AND password=? y devolver Boolean (rs.next()).
	       * Si dice "mostrar X si es tipo 1 e Y si es tipo 2" -> leer tipo y hacer segunda query según tipo.
	   - S (Salida): un POJO (o null si no existe en BD).
	   ===================================================================== */
	@Override
	public Libro buscarPorId(String id) throws BusinessException {
		
		Connection con = ConexionJdbc.getConnection();
		PreparedStatement pstm = null;
		ResultSet rs = null;
		String sql;
		Libro l = null;
		
		// [SI DICE "dado el nombre de departamento obtener su ID"]: SELECT iddepartamento FROM departamento WHERE nombre=? (devolver Integer o null)
		sql = "SELECT * FROM libro WHERE isbn=?";
		try {
			pstm = con.prepareStatement(sql);
			pstm.setString(1, id);
			rs = pstm.executeQuery();
			
			// [OJO]: en el examen usa mejor if (rs.next()) en vez de rs.first()
			if (rs.first()) {
				l = new Libro();
				l.setIsbn(id);
				l.setTitulo(rs.getString(2));
				l.setAutor(rs.getString(3));
				// [SI LA COLUMNA NUMÉRICA ADMITE NULL]: (Integer) rs.getObject(...) evita convertir NULL en 0
				l.setNumPaginas((Integer) rs.getObject("numPaginas"));
				//l.setPrecio(rs.getBigDecimal("precio"));
				
				l.setFechaAlta(rs.getTimestamp("fechaAlta") == null ? null : rs.getTimestamp("fechaAlta").toLocalDateTime());
				// l.setFechaAlta(rs.getDate("fechaAlta") == null ? null : rs.getDate("fechaAlta").toLocalDate()); // [SI ES DATE con LocalDate]
				// l.setFechaAlta(rs.getDate("fechaAlta")); // [SI ES DATE antiguo java.util.Date]
				
			}
			
		} catch (SQLException e) {
			e.printStackTrace();
			throw new BusinessException("Error al buscar");
		} finally {
			// [OJO]: en el examen cierra mejor rs antes que pstm
			ConexionJdbc.cerrar(pstm);
			ConexionJdbc.cerrar(rs);
		}
		
		return l;
	}
	
	/* =====================================================================
	   SI EL ENUNCIADO DICE: "Listar / mostrar todos los..." (sin mezclar tablas)
	   - E (Entradas): ninguna (o un String texto si dice "que contenga...").
	   - R (Reglas): plural ("todos", "los") -> while (rs.next()).
	   - S (Salida): List<POJO> (lista vacía si no hay filas).
	   ===================================================================== */
	@Override
	public List<Libro> buscarTodos() throws BusinessException {
		List<Libro> result = new ArrayList<>();
		Connection con = ConexionJdbc.getConnection();
		PreparedStatement pstm = null;
		ResultSet rs = null;
		try {
			// [SI DICE "que contenga un texto"]: WHERE titulo LIKE ? ORDER BY titulo  y  pstm.setString(1, "%" + texto + "%");
			// [SI DICE "ordenado por..."]: añadir ORDER BY columna (DESC si pide de mayor a menor)
			pstm = con.prepareStatement("SELECT * FROM libro ORDER BY isbn");
			rs = pstm.executeQuery();
			while (rs.next()) {
				//double p = rs.getDouble("precio");
				//Double precio = rs.wasNull() ? null : p;
				result.add(new Libro(
						rs.getString("isbn"), 
						rs.getString("titulo"), 
						rs.getString("autor"),
						(Integer) rs.getObject("numPaginas"),
						//rs.getBigDecimal("precio")
						
						rs.getTimestamp("fechaAlta") == null ? null : rs.getTimestamp("fechaAlta").toLocalDateTime()));
						// rs.getDate("fechaAlta") == null ? null : rs.getDate("fechaAlta").toLocalDate() // [SI ES DATE con LocalDate]
						// rs.getDate("fechaAlta") // [SI ES DATE antiguo java.util.Date]
			}
			return result;
		} catch (SQLException e) {
			e.printStackTrace();
			throw new BusinessException("Error al consultar");
		} finally {
			ConexionJdbc.cerrar(rs);
			ConexionJdbc.cerrar(pstm);
		}
	}
	
	
	/* =====================================================================
	   SI EL ENUNCIADO DICE: "Si el [registro] ya existe, actualizarlo;
	   si no existe, insertarlo" (guardar o actualizar / upsert)
	   - E (Entradas): un POJO con su PK rellena.
	   - R (Reglas): comprobar si existe en BD con buscarPorId(pk).
	       * == null -> NO existe -> grabar(l)
	       * != null -> SÍ existe -> actualizar(l)
	   - S (Salida): void.
	   ===================================================================== */
	@Override
	public void grabarOActualizar(Libro l) throws BusinessException {
		// [OJO]: la versión de DaoArticulo tenía "!=" (al revés). SIEMPRE "==".
		if (buscarPorId(l.getIsbn()) == null) {
			grabar(l);
		} else {
			actualizar(l);
		}
	}
	
	
	
	/* =====================================================================
	   SI EL ENUNCIADO DICE: "Obtener/listar [datos de varias tablas] filtrando por
	   A y B, o solo por uno de los dos, o por ninguno (en ese caso mostrar todos)"
	   - E (Entradas): los filtros del enunciado (null o "" cuando no se filtra).
	   - R (Reglas):
	       * "por A, B o ninguno" -> WHERE 1=1 + if iguales para SQL y para i++.
	       * "mezcla columnas de 2+ tablas" -> JOIN (o LEFT JOIN si dice "aunque no tenga...").
	       * "que contenga / parte de" -> LIKE ? y "%" + texto + "%" en Java.
	       * "cuántos... ha hecho cada..." -> COUNT(*) AS total + GROUP BY (todas las columnas no agregadas).
	       * "entre dos fechas / sin repetir" -> DISTINCT + WHERE col BETWEEN ? AND ?.
	   - S (Salida):
	       * List<String> (o List<Object[]> si el enunciado/esqueleto te obliga a esa firma).
	       * Si todas las columnas son de UNA sola tabla -> List<POJO> parcial.
	   ===================================================================== */
	//Ejercicio 4.
	public List<String> ejer3 (String login, String tipoOperacion) throws BusinessException {

			List<String> result = new ArrayList<String>();
	
			// 2. Pedimos la conexión activa que previamente abrió la clase de la interfaz
			Connection con = ConexionJdbc.getConnection();
	
			PreparedStatement pstm = null;
			ResultSet rs = null;
	
			try {
				// 1. PLANTILLA SQL BASE
				// [SI DICE "junto con el nombre/título de otra tabla"]: usar JOIN (LEFT JOIN si alguna FK puede ser NULL).
				// [SI DOS TABLAS REPITEN "nombre"]: poner alias obligatorios (m.nombre AS nomMascota, v.nombre AS nomVet).
				// JOIN une 'operacion' con 'libro' por el isbn para poder sacar titulo y autor junto a la fecha.
				// WHERE 1=1 siempre es verdadero: sirve como ancla para poder añadir "AND ..." sin comprobar
				// si es el primer filtro y, si no se añade ninguno (usuario pulsa Enter en todo), devuelve todas las filas.
				String sql = "SELECT l.titulo, l.autor, o.fechaInicio "
						+ "FROM operacion o "
						+ "JOIN libro l ON o.isbn = l.isbn "
						+ "WHERE 1=1";

				// 2. PRIMER BLOQUE DE IF: dibujar los huecos (?) en el texto SQL
				// [SI EL ENUNCIADO DICE "opcional / o por ninguno"]: cada filtro lleva su if.
				// Comprobamos dos cosas: != null (evita NullPointerException) y !isEmpty() (detecta el Enter / "").
				// [SI EL FILTRO ES Integer O LocalDate]: solo se comprueba (campo != null), SIN .isEmpty().
				// OJO al espacio delante de " AND": si no lo pones, se pegaría a "1=1AND" y daría error de sintaxis SQL.
				if (login != null && !login.isEmpty()) {
					sql += " AND o.login = ?";
				}

				if (tipoOperacion != null && !tipoOperacion.isEmpty()) {
					// [SI DICE "que contenga / parte del texto"]: cambiar "=" por "LIKE ?"
					sql += " AND o.tipoOperacion = ?";
				}
				
				// DAO filtro dinámico (WHERE 1=1):
				// if (precioMax != null) sql += " AND precio <= ?";
				// if (precioMax != null) pstm.setBigDecimal(i++, precioMax);
				
				// [SI PIDE FILTRAR POR UN DÍA / FECHA]:
				// sql += " AND o.fechaInicio = ?"; // (o " AND DATE(o.fechaInicio) = ?" si la columna en MySQL es DATETIME)
				// [SI DICE "entre dos fechas"]: sql += " AND DATE(o.fechaInicio) BETWEEN ? AND ?";

				// ORDER BY va SIEMPRE después de todos los AND del WHERE (orden obligatorio en SQL).
				// [SI HAY COUNT(*)]: GROUP BY va ANTES de ORDER BY y después de WHERE.
				// Igual que antes, deja un espacio delante de " ORDER BY".
				sql += " ORDER BY o.fechaInicio";

				// 3. PREPARAR LA CONSULTA
				// Aquí el texto SQL ya está terminado con 0, 1 o 2 huecos '?'.
				pstm = con.prepareStatement(sql);

				// 4. SEGUNDO BLOQUE DE IF: rellenar esos huecos (?) con los valores reales
				// En JDBC los '?' empiezan en 1. Usamos i++ (índice dinámico) porque si login viene vacío,
				// tipoOperacion pasa a ocupar la posición 1 en lugar de la 2.
				// Deben repetirse las MISMAS condiciones y en el MISMO orden que en el paso 2.
				int i = 1;
				if (login != null && !login.isEmpty()) {
					// [SI USASTE LIKE ?]: pstm.setString(i++, "%" + login + "%"); (los % SIEMPRE en Java)
					pstm.setString(i++, login);
				}

				if (tipoOperacion != null && !tipoOperacion.isEmpty()) {
					// toUpperCase() asegura que coincida con el ENUM en mayúsculas aunque el usuario escriba en minúsculas.
					pstm.setString(i++, tipoOperacion.toUpperCase());
				}
				
				// [SI FILTRAS POR FECHA LocalDate / java.util.Date]:
				// pstm.setDate(i++, Date.valueOf(fecha)); // (o new java.sql.Date(fecha.getTime()) si es java.util.Date)
				// [SI FILTRAS POR Integer]: pstm.setInt(i++, numero);

				// 5. EJECUTAR Y RECORRER RESULTADOS
				// executeQuery() se usa siempre para SELECT (executeUpdate() es para INSERT/UPDATE/DELETE).
				rs = pstm.executeQuery();

				// Usamos while (no if) porque pueden venir varias filas. rs.next() avanza fila a fila hasta que no quedan.
				// Al leer del ResultSet se usa el nombre de la columna sin alias ("titulo", no "l.titulo").
				// Usamos getTimestamp() en vez de getObject(..., LocalDateTime.class) para evitar el AbstractMethodError de DBCP antiguo.
				while (rs.next()) {
					// [SI TE EXIGEN List<Object[]>]: result.add(new Object[] { rs.getString("titulo"), rs.getString("autor"), rs.getTimestamp("fechaInicio") });
					// [SI HAY COUNT(*) AS total]: leer con rs.getInt("total") (no getDouble).
					result.add(rs.getString("titulo") + " | "
							+ rs.getString("autor") + " | "
							+ rs.getTimestamp("fechaInicio"));
					     // rs.getBigDecimal("precio");
					     // + rs.getDate("fechaInicio")); // Si fechaInicio es DATE (sirve igual para LocalDate y java.util.Date al imprimir texto)
				}

				// Aunque el return esté dentro del try, el bloque finally se ejecutará igualmente antes de salir (cierra rs y pstm).
				return result;
			
		} catch (SQLException e) {
			throw new BusinessException("Error al consultar");
		} finally {
			ConexionJdbc.cerrar(rs);
			ConexionJdbc.cerrar(pstm);
		}
	}
}


//=========================================================================
	// CHULETA EXAMEN — TODOS LOS PATRONES (PRÁCTICAS 1, 2, 3 Y UTILS)
	// =========================================================================

	// --- 2. CONTROLAR executeUpdate() == 0 EN UPDATE / DELETE ---
	// if (pstm.executeUpdate() == 0) {
	//     throw new BusinessException("Elemento no encontrado");
	// }

	// --- 3. UPSERT: grabarOActualizar (corregido: == null llama a grabar) ---
	// @Override
	// public void grabarOActualizar(Libro l) throws BusinessException {
	//     if (l.getIsbn() == null || buscarPorId(l.getIsbn()) == null) {
	//         grabar(l);
	//     } else {
	//         actualizar(l);
	//     }
	// }

	// --- 4. VALIDAR LOGIN (ejer 5.2 - DaoUsuario.testUsuario) ---
	// public Boolean testUsuario(String username, String password) throws BusinessException {
	//     Connection con = ConexionJdbc.getConnection();
	//     PreparedStatement pstm = null;
	//     ResultSet rs = null;
	//     try {
	//         String sql = "SELECT idusuario FROM usuario WHERE username = ? AND password = ?";
	//         pstm = con.prepareStatement(sql);
	//         pstm.setString(1, username);
	//         pstm.setString(2, password);
	//         rs = pstm.executeQuery();
	//         return rs.next(); // true si existe coincidencia
	//     } catch (SQLException e) {
	//         e.printStackTrace();
	//         throw new BusinessException("Error al consultar");
	//     } finally {
	//         ConexionJdbc.cerrar(rs);
	//         ConexionJdbc.cerrar(pstm);
	//     }
	// }

	// --- 5. BUSCAR ID POR NOMBRE EXACTO (ejer 5.4 y b1) ---
	// public Integer buscarIdPorNombre(String nombre) throws BusinessException {
	//     Connection con = ConexionJdbc.getConnection();
	//     PreparedStatement pstm = null;
	//     ResultSet rs = null;
	//     try {
	//         String sql = "SELECT iddepartamento FROM departamento WHERE nombre = ?";
	//         pstm = con.prepareStatement(sql);
	//         pstm.setString(1, nombre);
	//         rs = pstm.executeQuery();
	//         if (rs.next()) {
	//             return rs.getInt("iddepartamento");
	//         }
	//         return null;
	//     } catch (SQLException e) {
	//         e.printStackTrace();
	//         throw new BusinessException("Error al consultar");
	//     } finally {
	//         ConexionJdbc.cerrar(rs);
	//         ConexionJdbc.cerrar(pstm);
	//     }
	// }

	// --- 6. BUSCAR List<POJO> CON LIKE (Práctica Utils: getDepartamentsPerNom) ---
	// public List<Libro> buscarPorTitulo(String texto) throws BusinessException {
	//     List<Libro> lista = new ArrayList<>();
	//     Connection con = ConexionJdbc.getConnection();
	//     PreparedStatement pstm = null;
	//     ResultSet rs = null;
	//     try {
	//         String sql = "SELECT * FROM libro WHERE titulo LIKE ? ORDER BY titulo";
	//         pstm = con.prepareStatement(sql);
	//         pstm.setString(1, "%" + texto + "%"); // Los % SIEMPRE en Java
	//         rs = pstm.executeQuery();
	//         while (rs.next()) {
	//             lista.add(new Libro(rs.getString("isbn"), rs.getString("titulo"),
	//                     rs.getString("autor"), (Integer) rs.getObject("numPaginas"),
	//                     rs.getTimestamp("fechaAlta") == null ? null : rs.getTimestamp("fechaAlta").toLocalDateTime()));
	//         }
	//         return lista;
	//     } catch (SQLException e) {
	//         e.printStackTrace();
	//         throw new BusinessException("Error al consultar");
	//     } finally {
	//         ConexionJdbc.cerrar(rs);
	//         ConexionJdbc.cerrar(pstm);
	//     }
	// }

	// --- 7. REGLA CRUZADA EN MÉTODO PRIVADO (DaoUsuario.comprobarTipoUsuario) ---
	// Llamar al inicio de grabar(u) y actualizar(u):
	// private void comprobarTipoUsuario(Usuario u) throws BusinessException {
	//     Integer tipo = u.getTipo();
	//     if (tipo == null) throw new BusinessException("Tipo obligatorio");
	//     if (tipo.equals(DaoTipoUsuario.PROFESOR)) {
	//         if (u.getDepartamento() == null || u.getGrupo() != null)
	//             throw new BusinessException("Profesor: departamento obligatorio y grupo null");
	//     } else if (tipo.equals(DaoTipoUsuario.ALUMNO)) {
	//         if (u.getGrupo() == null || u.getDepartamento() != null)
	//             throw new BusinessException("Alumno: grupo obligatorio y departamento null");
	//     } else if (tipo.equals(DaoTipoUsuario.PAS)) {
	//         if (u.getDepartamento() != null || u.getGrupo() != null)
	//             throw new BusinessException("PAS: sin grupo ni departamento");
	//     }
	// }
	// Al grabar/actualizar usar setObject / setNull para grupo y departamento (NUNCA setInt directo).

	// --- 8. CONSULTA RAMIFICADA SEGÚN TIPO (ejer 5.3 - buscar_dept_grup) ---
	// public String buscarDeptOGrupo(Integer idUsuario) throws BusinessException {
	//     Connection con = ConexionJdbc.getConnection();
	//     PreparedStatement pstm = null, pstm2 = null;
	//     ResultSet rs = null, rs2 = null;
	//     try {
	//         pstm = con.prepareStatement("SELECT tipo, departamento, grupo FROM usuario WHERE idusuario = ?");
	//         pstm.setInt(1, idUsuario);
	//         rs = pstm.executeQuery();
	//         if (!rs.next()) throw new BusinessException("El usuario no existe");
	//         int tipo = rs.getInt("tipo");
	//         if (tipo == 1) {
	//             pstm2 = con.prepareStatement("SELECT nombre FROM departamento WHERE iddepartamento = ?");
	//             pstm2.setInt(1, rs.getInt("departamento"));
	//         } else if (tipo == 2) {
	//             pstm2 = con.prepareStatement("SELECT nombre FROM grupo WHERE idgrupo = ?");
	//             pstm2.setString(1, rs.getString("grupo"));
	//         } else {
	//             throw new BusinessException("El usuario es PAS");
	//         }
	//         rs2 = pstm2.executeQuery();
	//         if (rs2.next()) return rs2.getString("nombre");
	//         throw new BusinessException("No se encontró departamento ni grupo");
	//     } catch (SQLException e) {
	//         e.printStackTrace();
	//         throw new BusinessException("Error al consultar");
	//     } finally {
	//         ConexionJdbc.cerrar(rs2);
	//         ConexionJdbc.cerrar(pstm2);
	//         ConexionJdbc.cerrar(rs);
	//         ConexionJdbc.cerrar(pstm);
	//     }
	// }

	// --- 9. PRÁCTICA 2: b1 / b2 / b3 / b4 (ESTADOS Y BAJA LÓGICA) ---
	// b1 (alta): en grabar() ignorar el estado recibido y fijar pstm.setString(idx, "operativo");
	//
	// b2 (actualizar_estado validando transición):
	// public void actualizarEstado(Integer id, String nuevoEstado) throws BusinessException {
	//     if (!"operativo".equals(nuevoEstado) && !"mantenimiento".equals(nuevoEstado)) {
	//         throw new BusinessException("Solo se puede actualizar a operativo o mantenimiento");
	//     }
	//     Connection con = ConexionJdbc.getConnection();
	//     PreparedStatement pstm = null, pstm2 = null;
	//     ResultSet rs = null;
	//     try {
	//         pstm = con.prepareStatement("SELECT estado FROM articulo WHERE idarticulo = ?");
	//         pstm.setInt(1, id);
	//         rs = pstm.executeQuery();
	//         if (!rs.next()) throw new BusinessException("No existe un artículo con ese id");
	//         if ("retirado".equals(rs.getString("estado"))) {
	//             throw new BusinessException("No se puede modificar un artículo retirado");
	//         }
	//         pstm2 = con.prepareStatement("UPDATE articulo SET estado = ? WHERE idarticulo = ?");
	//         pstm2.setString(1, nuevoEstado);
	//         pstm2.setInt(2, id);
	//         pstm2.executeUpdate();
	//     } catch (SQLException e) {
	//         e.printStackTrace();
	//         throw new BusinessException("Error al actualizar estado");
	//     } finally {
	//         ConexionJdbc.cerrar(pstm2);
	//         ConexionJdbc.cerrar(rs);
	//         ConexionJdbc.cerrar(pstm);
	//     }
	// }
	//
	// b3 (baja lógica / soft delete con curdate() en MySQL — en vez de DELETE):
	// // Primero validar con buscarPorId que existe y no está ya en "retirado".
	// // SQL: UPDATE articulo SET fechabaja = curdate(), usuariobaja = ?, estado = 'retirado' WHERE idarticulo = ?
	// // (Si te piden guardar fecha introducida en vez de hoy: fechabaja = ? y setDate)
	//
	// b4 (actualización masiva — NO estaba en DaoArticulo.java):
	// public int retirarConFechaBaja() throws BusinessException {
	//     Connection con = ConexionJdbc.getConnection();
	//     PreparedStatement pstm = null;
	//     try {
	//         String sql = "UPDATE articulo SET estado = 'retirado' "
	//                 + "WHERE fechabaja IS NOT NULL AND estado <> 'retirado'";
	//         pstm = con.prepareStatement(sql);
	//         return pstm.executeUpdate(); // Devuelve cuántas filas cambió
	//     } catch (SQLException e) {
	//         e.printStackTrace();
	//         throw new BusinessException("Error al actualizar");
	//     } finally {
	//         ConexionJdbc.cerrar(pstm);
	//     }
	// }

	// --- 10. PRÁCTICA 3: c1 Y c2 (PRÉSTAMO Y DEVOLUCIÓN 0–30 DÍAS) ---
	// c1 (comprobar si se puede prestar -> devuelve Boolean):
	// public Boolean puedePrestar(Integer idUsuario, Integer idArticulo) throws BusinessException {
	//     Connection con = ConexionJdbc.getConnection();
	//     PreparedStatement pstm = null, pstm2 = null, pstm3 = null;
	//     ResultSet rs = null, rs2 = null, rs3 = null;
	//     try {
	//         // 1. Artículo existe y está 'operativo'
	//         pstm = con.prepareStatement("SELECT estado FROM articulo WHERE idarticulo = ?");
	//         pstm.setInt(1, idArticulo);
	//         rs = pstm.executeQuery();
	//         if (!rs.next() || !"operativo".equals(rs.getString("estado"))) return false;
	//         // 2. Usuario sin préstamo activo (fechadevolucion IS NULL)
	//         pstm2 = con.prepareStatement("SELECT 1 FROM salida WHERE usuario = ? AND fechadevolucion IS NULL");
	//         pstm2.setInt(1, idUsuario);
	//         rs2 = pstm2.executeQuery();
	//         if (rs2.next()) return false;
	//         // 3. Artículo sin préstamo activo
	//         pstm3 = con.prepareStatement("SELECT 1 FROM salida WHERE articulo = ? AND fechadevolucion IS NULL");
	//         pstm3.setInt(1, idArticulo);
	//         rs3 = pstm3.executeQuery();
	//         return !rs3.next();
	//     } catch (SQLException e) {
	//         e.printStackTrace();
	//         throw new BusinessException("Error al comprobar préstamo");
	//     } finally {
	//         ConexionJdbc.cerrar(rs3); ConexionJdbc.cerrar(pstm3);
	//         ConexionJdbc.cerrar(rs2); ConexionJdbc.cerrar(pstm2);
	//         ConexionJdbc.cerrar(rs);  ConexionJdbc.cerrar(pstm);
	//     }
	// }
	//
	// c2 (devolución validando 0 a 30 días DENTRO del DAO):
	// // if (fechaDev.isBefore(fechaSalida))
	// //     throw new BusinessException("La devolución no puede ser anterior a la salida");
	// // if (fechaDev.isAfter(fechaSalida.plusDays(30)))
	// //     throw new BusinessException("La devolución no puede superar los 30 días");
	// // UPDATE salida SET fechadevolucion = ? WHERE idsalida = ?
	// // (Sirve igual con LocalDateTime y LocalDate)

	// --- 11. INFORMES: d1, d2, d3, d4, POJO-FILTRO Y TRIPLE JOIN ---

	// d1 (List<POJO> parcial — estilo DaoArticulo.listar_filtro_art):
	// while (rs.next()) {
	//     Articulo a = new Articulo();
	//     a.setIdArticulo(rs.getInt("idarticulo"));
	//     a.setNumserie(rs.getString("numserie"));
	//     a.setEstado(rs.getString("estado"));
	//     result.add(a);
	// }

	// d2 (filtro dinámico con fecha LocalDate; si en MySQL es DATETIME usar DATE(a.fechaalta) = ?):
	// String sql = "SELECT a.idarticulo, a.numserie, m.descripcion "
	//         + "FROM articulo a LEFT JOIN modeloarticulo m ON a.modelo = m.idmodeloarticulo WHERE 1=1";
	// if (departamento != null) sql += " AND a.departamento = ?";
	// if (fechaAlta != null)    sql += " AND a.fechaalta = ?";
	// sql += " ORDER BY a.idarticulo";
	// // Parámetros con int i = 1: setInt(i++, departamento) y setDate(i++, java.sql.Date.valueOf(fechaAlta))
	// // Retorno: result.add(rs.getInt("idarticulo") + " | " + rs.getString("numserie") + " | " + rs.getString("descripcion"));
	// // (Si exigen List<Object[]>: result.add(new Object[] { rs.getInt("idarticulo"), rs.getString("numserie"), rs.getString("descripcion") });)

	// d3 (COUNT + GROUP BY completo — estilo cont_articulos):
	// String sql = "SELECT u.nombre, u.apellido1, d.nombre AS dept, COUNT(*) AS total "
	//         + "FROM articulo a "
	//         + "JOIN usuario u ON a.usuarioalta = u.idusuario "
	//         + "LEFT JOIN departamento d ON u.departamento = d.iddepartamento "
	//         + "WHERE u.tipo = 1 "
	//         + "GROUP BY u.idusuario, u.nombre, u.apellido1, d.nombre "
	//         + "ORDER BY total DESC";
	// // result.add(rs.getString("nombre") + " " + rs.getString("apellido1") + " | " + rs.getString("dept") + " | " + rs.getInt("total"));

	// d4 (BETWEEN + DISTINCT con LEFT JOIN en UNA sola query):
	// String sql = "SELECT DISTINCT u.nombre, u.apellido1, d.nombre AS dept, g.nombre AS grupo "
	//         + "FROM salida s "
	//         + "JOIN usuario u ON s.usuario = u.idusuario "
	//         + "LEFT JOIN departamento d ON u.departamento = d.iddepartamento "
	//         + "LEFT JOIN grupo g ON u.grupo = g.idgrupo "
	//         + "WHERE s.fechasalida BETWEEN ? AND ? "
	//         + "ORDER BY u.nombre";
	// // (Si filtro es LocalDate y columna es DATETIME -> WHERE DATE(s.fechasalida) BETWEEN ? AND ?)
	// // Al leer: si rs.getString("dept") != null mostrar dept; si no, grupo.
	// // (Alternativa de tu profe: 2 queries separadas con pstm y pstm2, una u.tipo=1 y otra u.tipo=2.)

	// Filtro dinámico recibiendo un POJO (corregido, nunca != ""):
	// String sql = "SELECT * FROM usuario WHERE 1=1";
	// if (u.getNombre() != null && !u.getNombre().isEmpty())       sql += " AND nombre = ?";
	// if (u.getApellido1() != null && !u.getApellido1().isEmpty()) sql += " AND apellido1 = ?";
	// if (u.getApellido2() != null && !u.getApellido2().isEmpty()) sql += " AND apellido2 = ?";

	// Triple JOIN filtrando por nombre de tabla catálogo (DaoDepartamento.buscarProfesores):
	// String sql = "SELECT u.nombre, u.apellido1, u.apellido2 FROM usuario u "
	//         + "JOIN tipousuario t ON u.tipo = t.idtipousuario "
	//         + "JOIN departamento d ON u.departamento = d.iddepartamento "
	//         + "WHERE t.nombre = 'Profesor' AND d.nombre = ?";
