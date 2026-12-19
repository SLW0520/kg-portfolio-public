package com.portfolio.kg.model;

import java.io.Serializable;
import java.util.Map;

public class Result implements Serializable {
    /*状态码*/
    private int status;
    /*信息*/
    private String msg;
    /*数据*/
    private Object data;
    private long total;

    public long getTotal() {
        return total;
    }

    public void setTotal(long total) {
        this.total = total;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public String getMsg() {
        return msg;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }

    public Object getData() {
        return data;
    }

    public void setData(Object data) {
        this.data = data;
    }

    public static Result success(Object data) {
        Result result = new Result();
        result.setStatus(200);
        result.setData(data);
        return result;
    }

    public static Result error(Object data) {
        Result result = new Result();
        result.setStatus(200);
        result.setData(data);
        return result;
    }

    public static Result fail(int code, String msg) {
        Result result = new Result();
        result.setMsg(msg);
        result.setStatus(code);
        return result;
    }

    public void insertSuccess(){
        this.setMsg("新增成功");
        this.setStatus(200);
    }

    public void insertError(){
        this.setMsg("新增失败");
        this.setStatus(400);
    }

    public void deleteSuccess(){
        this.setMsg("删除成功");
        this.setStatus(200);
    }

    public void deleteError(){
        this.setMsg("删除失败");
        this.setStatus(400);
    }

    public void updateSuccess(){
        this.setMsg("更新成功");
        this.setStatus(200);
    }

    public void updateError(){
        this.setMsg("更新失败");
        this.setStatus(400);
    }

    public void analysisSuccess(Map<String, Object> data){
        this.setMsg("解析成功");
        this.setStatus(200);
        this.setData(data);
    }

    public void analysisError(){
        this.setMsg("解析失败");
        this.setStatus(404);
    }

    @Override
    public String toString() {
        return "Result{" +
                "status=" + status +
                ", msg='" + msg + '\'' +
                ", data=" + data +
                '}';
    }
}
