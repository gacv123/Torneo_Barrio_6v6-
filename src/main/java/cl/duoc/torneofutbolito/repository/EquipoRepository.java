package cl.duoc.torneofutbolito.repository;

import cl.duoc.torneofutbolito.dao.EquipoDAO;
import cl.duoc.torneofutbolito.dao.PersistenciaException;
import cl.duoc.torneofutbolito.model.Equipo;
import cl.duoc.torneofutbolito.model.ValidacionNegocioException;

import java.util.List;

public class EquipoRepository {

    private final EquipoDAO equipoDAO;

    public EquipoRepository(EquipoDAO equipoDAO) {
        this.equipoDAO = equipoDAO;
    }

    public List<Equipo> obtenerTodos() throws PersistenciaException {
        return equipoDAO.listarTodos();
    }

    public void registrarEquipo(Equipo equipo) throws ValidacionNegocioException, PersistenciaException {
        if (equipoDAO.buscarPorCodigo(equipo.getCodigo()) != null) {
            throw new ValidacionNegocioException("Ya existe un equipo registrado con el código " + equipo.getCodigo() + ".");
        }
        equipoDAO.guardar(equipo);
    }

    public void actualizarEquipo(Equipo equipo) throws PersistenciaException {
        equipoDAO.actualizar(equipo);
    }

    public void eliminarEquipo(String codigo) throws PersistenciaException {
        equipoDAO.eliminar(codigo);
    }
}