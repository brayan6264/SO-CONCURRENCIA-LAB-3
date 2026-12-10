package edu.so.lab.infrastructure.persistence;

/** SAFE usa locks explicitos; UNSAFE omite los locks para evidenciar las carreras. */
public enum ConcurrencyMode { SAFE, UNSAFE }
