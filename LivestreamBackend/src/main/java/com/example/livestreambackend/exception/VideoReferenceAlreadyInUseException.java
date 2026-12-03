package com.example.livestreambackend.exception;

/**
 * Thrown when a video is created with a reference to the video service that another video already uses.
 * The reference points at one file at the video service, so two videos cannot share it.
 */
public class VideoReferenceAlreadyInUseException extends RuntimeException {

    public VideoReferenceAlreadyInUseException(String message) {
        super(message);
    }
}
