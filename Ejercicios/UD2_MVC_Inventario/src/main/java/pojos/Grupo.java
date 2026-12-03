package pojos;

import java.util.Objects;

public class Grupo {
	
	private String idgrupo;
	private String nombre;
	
	public Grupo(String idgrupo, String nombre) {
		super();
		this.idgrupo = idgrupo;
		this.nombre = nombre;
	}

	public Grupo() {
		super();
		// TODO Auto-generated constructor stub
	}

	public String getIdgrupo() {
		return idgrupo;
	}

	public void setIdgrupo(String idgrupo) {
		this.idgrupo = idgrupo;
	}

	public String getNombre() {
		return nombre;
	}

	public void setNombre(String nombre) {
		this.nombre = nombre;
	}

	@Override
	public String toString() {
		return "Grupo [idgrupo=" + idgrupo + ", nombre=" + nombre + "]";
	}

	@Override
	public int hashCode() {
		return Objects.hash(idgrupo, nombre);
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		Grupo other = (Grupo) obj;
		return Objects.equals(idgrupo, other.idgrupo) && Objects.equals(nombre, other.nombre);
	}
	
	public int compareTo(String anotherInteger) {
		return idgrupo.compareTo(anotherInteger);
	}

}
