	package com.ProyectoFinalDAM.biblioteca.repositorios;
	
	import org.springframework.data.jpa.repository.JpaRepository;
	import org.springframework.stereotype.Repository;
	
	import com.ProyectoFinalDAM.biblioteca.modelo.Usuario;
	
	@Repository
	public interface UsuarioRepositorio extends JpaRepository<Usuario,Long> {
		Usuario findByCorreoElectronico(String correo);
	
	}
