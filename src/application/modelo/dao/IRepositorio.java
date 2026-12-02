package application.modelo.dao;

import java.util.List;

public interface IRepositorio<T> {
    boolean registrar(T entidad);
    boolean actualizar(T entidad);
    boolean eliminarLogico(int id);
    T buscarPorId(int id);
    List<T> listarTodos();
}