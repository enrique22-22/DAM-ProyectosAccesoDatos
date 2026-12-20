package pojos;

import java.time.LocalDateTime;
import java.util.Objects;

public class Pelicula {

	private String codigo;
	private String titulo;
	private String director;
	private Integer duracionMin;
	private LocalDateTime fechaAlta;
	
	
	public Pelicula() {
		super();
		// TODO Auto-generated constructor stub
	}

	public Pelicula(String codigo, String titulo, String director, Integer duracionMin, LocalDateTime fechaAlta) {
		super();
		this.codigo = codigo;
		this.titulo = titulo;
		this.director = director;
		this.duracionMin = duracionMin;
		this.fechaAlta = fechaAlta;
	}

	public String getCodigo() {
		return codigo;
	}

	public void setCodigo(String codigo) {
		this.codigo = codigo;
	}

	public String getTitulo() {
		return titulo;
	}

	public void setTitulo(String titulo) {
		this.titulo = titulo;
	}

	public String getDirector() {
		return director;
	}

	public void setDirector(String director) {
		this.director = director;
	}

	public Integer getDuracionMin() {
		return duracionMin;
	}

	public void setDuracionMin(Integer duracionMin) {
		this.duracionMin = duracionMin;
	}

	public LocalDateTime getFechaAlta() {
		return fechaAlta;
	}

	public void setFechaAlta(LocalDateTime fechaAlta) {
		this.fechaAlta = fechaAlta;
	}

	@Override
	public int hashCode() {
		return Objects.hash(codigo);
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		Pelicula other = (Pelicula) obj;
		return Objects.equals(codigo, other.codigo);
	}

	@Override
	public String toString() {
		return "Pelicula [codigo=" + codigo + ", titulo=" + titulo + ", director=" + director + ", duracionMinima="
				+ duracionMin + ", fechaAlta=" + fechaAlta + "]";
	}
	
	
}
