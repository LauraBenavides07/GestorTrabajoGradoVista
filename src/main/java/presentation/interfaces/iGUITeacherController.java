package presentation.interfaces;

import edu.unicauca.presentation.TeacherView;
/**
 * Contrato para los controladores del modulo de profesor
 * @see iGUITeacher
 * 
 * @author javiersolanop777
 */
public interface iGUITeacherController {
    
    /**
     * Metodo para la arrancar la vista
     */
    void run();
    
    /**
     * Metodo para guardar un proyecto
     * 
     * @param prmGUITeacher Recibe la referencia de la vista
     */
    void saveProject(TeacherView prmGUITeacher);
    
    /**
     * Metodo para la definicion de la accion de cerrar sesion
     * 
     * @param prmGUITeacher Recibe la referencia de la vista
     */
    void logout(TeacherView prmGUITeacher);
}
