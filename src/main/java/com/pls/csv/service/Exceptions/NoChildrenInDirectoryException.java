package com.pls.csv.service.Exceptions;

public class NoChildrenInDirectoryException extends RuntimeException {

    public NoChildrenInDirectoryException(String filePath) {
        super("Directory has no children: " + filePath);
    }

    public NoChildrenInDirectoryException() {
        super("Directory has no children");
    }

}
