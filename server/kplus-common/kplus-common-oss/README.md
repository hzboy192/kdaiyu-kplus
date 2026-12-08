# 对象存储模块

提供阿里云Oss、腾讯云Oss、七牛Oss、华为云Oss等存储厂商提供的存储服务。

参考开源项目x-file-storage, 不要全部拷贝，更加需要添加自己的存储厂商。

[x-file-storage项目](https://gitee.com/dromara/x-file-storage)

# 1.实现方案

    不同的存储厂商，需要实现不同的接口,但需要继承FileService实现上传、下载等基础功能，并注册到spring容器中。根据配置文件选择对应的实现类。

# 2.使用方法

    通过url路径匹配不同的厂商，如oss/minio,oss/aliyun,oss/tencent,oss/qiniu,oss/huawei...。每个厂商都有对应的实现类。

## 2.1 minio

## 2.2 阿里云Oss

## 2.3 腾讯云Oss

