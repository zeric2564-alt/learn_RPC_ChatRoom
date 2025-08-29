package cn.itcast.message;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.ToString;

@Getter
@ToString(callSuper = true)
@AllArgsConstructor
public class RpcMessageRequest extends Message{
    private String interfaceName;
    private String methodName;
    private Class<?>  returnType;
    private Class[] parameterTypes;
    private Object[] parameterValue;
    @Override
    public int getMessageType() {
        return RPC_MESSAGE_TYPE_REQUEST;
    }
    public RpcMessageRequest(int sequenceId, String interfacename,String methodname,Class<?> returnType ,Class[] parameterTypes,Object[] parameterValue){
        super.setSequenceId(sequenceId);
        this.interfaceName = interfacename;
        this.methodName = methodname;
        this.returnType = returnType;
        this.parameterTypes = parameterTypes;
        this.parameterValue = parameterValue;
    }
}
