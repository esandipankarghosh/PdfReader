package com.example.PDF.Service.PdfReader;

import org.springframework.cache.Cache;

import java.util.concurrent.Callable;

public class UserDefineThread extends Thread implements Runnable, Cache  {

    private void PDFRead(){
        System.out.println("I am from pdfReader");
    }
    private void PDFWritter(){
        System.out.println("I am from pdfWritter");

    }
    public void pprinting(){
        System.out.println("I am out side of run");
    }



    @Override
    public void run() {
        PDFRead();
        PDFWritter();
    }

    @Override
    public Object getNativeCache() {
        return null;
    }

    @Override
    public ValueWrapper get(Object key) {
        return null;
    }

    @Override
    public <T> T get(Object key, Class<T> type) {
        return null;
    }

    @Override
    public <T> T get(Object key, Callable<T> valueLoader) {
        return null;
    }

    @Override
    public void put(Object key, Object value) {

    }

    @Override
    public void evict(Object key) {

    }

    @Override
    public void clear() {

    }
}
