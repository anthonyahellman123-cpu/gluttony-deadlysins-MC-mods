/* Forge 1.20.1: intercept direct health increases in addition to LivingHealEvent.
 * Map the mapped/SRG method name using Forge's coremod API. No global gamerule. */
function initializeCoreMod() {
    var ASMAPI = Java.type('net.minecraftforge.coremod.api.ASMAPI');
    var Opcodes = Java.type('org.objectweb.asm.Opcodes');
    var InsnList = Java.type('org.objectweb.asm.tree.InsnList');
    var VarInsnNode = Java.type('org.objectweb.asm.tree.VarInsnNode');
    var MethodInsnNode = Java.type('org.objectweb.asm.tree.MethodInsnNode');
    return {
        'wrath_trial_health_guard': {
            'target': {'type':'METHOD','class':'net.minecraft.world.entity.LivingEntity',
                'methodName':ASMAPI.mapMethod('m_21153_'),'methodDesc':'(F)V'},
            'transformer':function(method) {
                var list = new InsnList();
                list.add(new VarInsnNode(Opcodes.ALOAD,0));
                list.add(new VarInsnNode(Opcodes.FLOAD,1));
                list.add(new MethodInsnNode(Opcodes.INVOKESTATIC,
                    'com/anthonyahellman/gluttony/wrath/WrathTrialProtection','clamp',
                    '(Lnet/minecraft/world/entity/LivingEntity;F)F',false));
                list.add(new VarInsnNode(Opcodes.FSTORE,1));
                method.instructions.insert(list);
                return method;
            }
        }
    };
}
