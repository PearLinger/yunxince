package com.yunxince.intelligentsoul.service;

public interface InitSystemService {
    void initSystemProcess();

    void initNormalAccount();

    void initNormalRole();

    void initSuperAdminRoleAndRoleUser();

    void initNormalMenu();

    void initNormalRoleMenu();

    void initNormalRoleUser(String uid);

}
