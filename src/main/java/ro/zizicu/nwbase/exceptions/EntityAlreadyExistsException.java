package ro.zizicu.nwbase.exceptions;

public class EntityAlreadyExistsException extends RuntimeException {

	private static final long serialVersionUID = 1L;

	public EntityAlreadyExistsException(String s) {
		super(s);
	}
}
