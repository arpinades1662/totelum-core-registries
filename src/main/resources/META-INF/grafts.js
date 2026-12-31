// Forge up to 1.15.1 does not bring Mixin. These are the same changes that the mixins make in the rest of the versions.
// Each one only adds a call to a method of this mod; the names are the ones of the game when it runs.
var O = Java.type('org.objectweb.asm.Opcodes');
var InsnList = Java.type('org.objectweb.asm.tree.InsnList');
var InsnNode = Java.type('org.objectweb.asm.tree.InsnNode');
var VarInsnNode = Java.type('org.objectweb.asm.tree.VarInsnNode');
var FieldInsnNode = Java.type('org.objectweb.asm.tree.FieldInsnNode');
var MethodInsnNode = Java.type('org.objectweb.asm.tree.MethodInsnNode');
var JumpInsnNode = Java.type('org.objectweb.asm.tree.JumpInsnNode');
var LabelNode = Java.type('org.objectweb.asm.tree.LabelNode');
var ASMAPI = Java.type('net.minecraftforge.coremod.api.ASMAPI');

var COMMON = 'totelumarpinades/registries/impl/Grafts';
var CLIENT = 'totelumarpinades/registries/impl/client/ClientGrafts';
var HELD = 'totelumarpinades/registries/impl/client/HeldHooks';

var LIVING = 'net/minecraft/entity/LivingEntity';
var SOURCE = 'Lnet/minecraft/util/DamageSource;';
var STACK = 'Lnet/minecraft/item/ItemStack;';
var MODEL = 'Lnet/minecraft/client/renderer/model/IBakedModel;';
var VIEW = 'Lnet/minecraft/client/renderer/model/ItemCameraTransforms$TransformType;';
var SLOT = 'Lnet/minecraft/inventory/EquipmentSlotType;';
var PLAYER = 'Lnet/minecraft/client/entity/player/AbstractClientPlayerEntity;';
var POSE = 'Lcom/mojang/blaze3d/matrix/MatrixStack;';
var BUFFERS = 'Lnet/minecraft/client/renderer/IRenderTypeBuffer;';
var PART = 'Lnet/minecraft/client/renderer/model/ModelRenderer;';
var CONTEXT = '(Lnet/minecraft/item/BlockItemUseContext;Lnet/minecraft/block/BlockState;)Z';
var LIVING13 = 'net/minecraft/entity/EntityLivingBase';
var PLAYER13 = 'Lnet/minecraft/client/entity/AbstractClientPlayer;';
var CONTEXT13 = '(Lnet/minecraft/item/BlockItemUseContext;Lnet/minecraft/block/state/IBlockState;)Z';

// class, method, what to do, owner of the call, its name, whether it receives 'self' (the object and the arguments), 'args' or nothing, and more for some.
var ALL = [
    [LIVING, 'func_70071_h_', '()V', 'tail', COMMON, 'tick', 'self'],
    [LIVING, 'func_70645_a', '(' + SOURCE + ')V', 'head', COMMON, 'die', 'self'],
    [LIVING, 'func_70097_a', '(' + SOURCE + 'F)Z', 'cancel', COMMON, 'lost', 'self'],
    // Goes before the previous one: each one is put at the very start.
    [LIVING, 'func_70097_a', '(' + SOURCE + 'F)Z', 'change', COMMON, 'hurt', 'self'],
    [LIVING, 'func_213354_a', '(' + SOURCE + 'Z)V', 'cancel', COMMON, 'drops', 'self'],
    [LIVING, 'func_70031_b', '(Z)V', 'change', COMMON, 'sprint', 'self'],
    ['net/minecraft/entity/player/ServerPlayerEntity', 'func_70645_a', '(' + SOURCE + ')V', 'head', COMMON, 'die', 'self', LIVING],
    ['net/minecraft/item/BlockItem', 'func_195941_b', CONTEXT, 'head', COMMON, 'place', 'args'],
    ['net/minecraft/item/BedItem', 'func_195941_b', CONTEXT, 'head', COMMON, 'place', 'args'],

    ['net/minecraft/client/Minecraft', 'func_213237_g', '()Ljava/util/concurrent/CompletableFuture;', 'result', CLIENT, 'reloaded'],
    ['net/minecraft/client/Minecraft', 'func_147116_af', '()V', 'cancel', HELD, 'takesClicks'],
    ['net/minecraft/client/Minecraft', 'func_147115_a', '(Z)V', 'cancel', CLIENT, 'breaking'],
    ['net/minecraft/client/Minecraft', 'func_147121_ag', '()V', 'cancel', HELD, 'takesUse'],
    ['net/minecraft/client/entity/player/AbstractClientPlayerEntity', 'func_175156_o', '()F', 'result', HELD, 'zoom'],
    ['net/minecraft/client/gui/IngameGui', 'func_194798_c', '()V', 'cancel', HELD, 'hidesCrosshair'],
    ['net/minecraft/client/renderer/FirstPersonRenderer', 'func_78441_a', '()V', 'field', CLIENT, 'keep', null, 'field_187467_d', STACK],
    ['net/minecraft/util/MovementInputFromOptions', 'func_217607_a', '(ZZ)V', 'keys', CLIENT, 'down'],
    ['net/minecraft/util/MovementInputFromOptions', 'func_225607_a_', '(Z)V', 'keys', CLIENT, 'down'],
    ['net/minecraft/client/MouseHelper', 'func_198020_a', '(JDD)V', 'cancel', CLIENT, 'wheel', 'args'],
    ['net/minecraft/client/MouseHelper', 'func_198028_a', '()V', 'turn', CLIENT, 'slow'],
    ['net/minecraft/client/gui/screen/inventory/InventoryScreen', 'func_146976_a', '(FII)V', 'tail', CLIENT, 'inventory', 'self'],
    ['net/minecraft/client/gui/screen/inventory/InventoryScreen', 'render', '(IIF)V', 'tail', CLIENT, 'tooltip', 'args'],
    ['net/minecraft/client/renderer/entity/IronGolemRenderer', 'func_110775_a', '(Lnet/minecraft/entity/passive/IronGolemEntity;)Lnet/minecraft/util/ResourceLocation;', 'value', CLIENT, 'golem', 'args'],
    ['net/minecraft/client/renderer/entity/PlayerRenderer', 'func_217766_a', '(' + PLAYER + STACK + STACK + 'Lnet/minecraft/util/Hand;)Lnet/minecraft/client/renderer/entity/model/BipedModel$ArmPose;', 'value', CLIENT, 'pose', 'args'],

    // 1.14.
    ['net/minecraft/client/renderer/entity/model/BipedModel', 'func_212844_a_', '(L' + LIVING + ';FFFFFF)V', 'tail', CLIENT, 'arms', 'self'],
    ['net/minecraft/client/renderer/entity/layers/ArmorLayer', 'func_212842_a_', '(L' + LIVING + ';FFFFFFF)V', 'tail', CLIENT, 'wear', 'self'],
    ['net/minecraft/client/renderer/entity/layers/ArmorLayer', 'func_188361_a', '(L' + LIVING + ';FFFFFFF' + SLOT + ')V', 'cancel', CLIENT, 'plain', 'args'],
    ['net/minecraft/client/renderer/entity/PlayerRenderer', 'func_177138_b', '(' + PLAYER + ')V', 'tail', CLIENT, 'right', 'self'],
    ['net/minecraft/client/renderer/entity/PlayerRenderer', 'func_177139_c', '(' + PLAYER + ')V', 'tail', CLIENT, 'left', 'self'],
    ['net/minecraft/client/renderer/tileentity/ItemStackTileEntityRenderer', 'func_179022_a', '(' + STACK + ')V', 'cancel', 'totelumarpinades/registries/impl/client/Meshes', 'draw', 'args'],
    ['net/minecraft/client/renderer/ItemRenderer', 'func_184394_a', '(' + STACK + MODEL + VIEW + 'Z)V', 'head', CLIENT, 'place', 'args'],
    ['net/minecraft/client/renderer/ItemRenderer', 'func_184394_a', '(' + STACK + MODEL + VIEW + 'Z)V', 'returns', CLIENT, 'ground'],
    ['net/minecraft/client/renderer/ItemRenderer', 'func_191962_a', '(' + STACK + 'II' + MODEL + ')V', 'head', CLIENT, 'gui'],
    ['net/minecraft/client/renderer/ItemRenderer', 'func_191962_a', '(' + STACK + 'II' + MODEL + ')V', 'returns', CLIENT, 'ground'],

    // 1.13.2, where many things had other names.
    [LIVING13, 'func_70071_h_', '()V', 'tail', COMMON, 'tick', 'self'],
    [LIVING13, 'func_70645_a', '(' + SOURCE + ')V', 'head', COMMON, 'die', 'self'],
    [LIVING13, 'func_70097_a', '(' + SOURCE + 'F)Z', 'cancel', COMMON, 'lost', 'self'],
    [LIVING13, 'func_70097_a', '(' + SOURCE + 'F)Z', 'change', COMMON, 'hurt', 'self'],
    [LIVING13, 'func_70031_b', '(Z)V', 'change', COMMON, 'sprint', 'self'],
    [LIVING13, 'func_184610_a', '(ZI' + SOURCE + ')V', 'loot', COMMON, 'things'],
    ['net/minecraft/entity/EntityLiving', 'func_184610_a', '(ZI' + SOURCE + ')V', 'loot', COMMON, 'loot'],
    ['net/minecraft/entity/player/EntityPlayerMP', 'func_70645_a', '(' + SOURCE + ')V', 'head', COMMON, 'die', 'self', LIVING13],
    ['net/minecraft/item/ItemBlock', 'func_195941_b', CONTEXT13, 'head', COMMON, 'place', 'args'],
    ['net/minecraft/item/ItemBed', 'func_195941_b', CONTEXT13, 'head', COMMON, 'place', 'args'],
    ['net/minecraft/client/Minecraft', 'func_110436_a', '()V', 'tail', 'totelumarpinades/registries/impl/client/ClientHooks', 'reloaded'],
    ['net/minecraft/client/entity/AbstractClientPlayer', 'func_175156_o', '()F', 'result', HELD, 'zoom'],
    ['net/minecraft/client/gui/GuiIngame', 'func_194798_c', '(F)V', 'cancel', HELD, 'hidesCrosshair'],
    ['net/minecraft/util/MovementInputFromOptions', 'func_78898_a', '()V', 'keys', CLIENT, 'down'],
    ['net/minecraft/client/gui/inventory/GuiInventory', 'func_146976_a', '(FII)V', 'tail', CLIENT, 'inventory', 'self'],
    ['net/minecraft/client/gui/inventory/GuiInventory', 'func_73863_a', '(IIF)V', 'tail', CLIENT, 'tooltip', 'args'],
    ['net/minecraft/client/renderer/entity/RenderIronGolem', 'func_110775_a', '(Lnet/minecraft/entity/monster/EntityIronGolem;)Lnet/minecraft/util/ResourceLocation;', 'value', CLIENT, 'golem', 'args'],
    ['net/minecraft/client/renderer/entity/RenderPlayer', 'func_212499_a', '(' + PLAYER13 + STACK + ')Lnet/minecraft/client/renderer/entity/model/ModelBiped$ArmPose;', 'value', CLIENT, 'pose', 'args'],
    ['net/minecraft/client/renderer/entity/RenderPlayer', 'func_177138_b', '(' + PLAYER13 + ')V', 'tail', CLIENT, 'right', 'self'],
    ['net/minecraft/client/renderer/entity/RenderPlayer', 'func_177139_c', '(' + PLAYER13 + ')V', 'tail', CLIENT, 'left', 'self'],
    ['net/minecraft/client/renderer/entity/model/ModelBiped', 'func_78087_a', '(FFFFFFLnet/minecraft/entity/Entity;)V', 'tail', CLIENT, 'arms', 'self'],
    ['net/minecraft/client/renderer/entity/layers/LayerArmorBase', 'func_177141_a', '(L' + LIVING13 + ';FFFFFFF)V', 'tail', CLIENT, 'wear', 'args'],
    ['net/minecraft/client/renderer/entity/layers/LayerArmorBase', 'func_188361_a', '(L' + LIVING13 + ';FFFFFFFLnet/minecraft/inventory/EntityEquipmentSlot;)V', 'cancel', CLIENT, 'plain', 'args'],
    ['net/minecraft/client/renderer/tileentity/TileEntityItemStackRenderer', 'func_179022_a', '(' + STACK + ')V', 'cancel', 'totelumarpinades/registries/impl/client/Meshes', 'draw', 'args'],

    // 1.15.
    ['net/minecraft/client/renderer/entity/model/BipedModel', 'func_225597_a_', '(L' + LIVING + ';FFFFF)V', 'tail', CLIENT, 'arms', 'self'],
    ['net/minecraft/client/renderer/entity/layers/ArmorLayer', 'func_225628_a_', '(' + POSE + BUFFERS + 'IL' + LIVING + ';FFFFFF)V', 'tail', CLIENT, 'wear', 'self'],
    ['net/minecraft/client/renderer/entity/layers/ArmorLayer', 'func_229129_a_', '(' + POSE + BUFFERS + 'L' + LIVING + ';FFFFFF' + SLOT + 'I)V', 'cancel', CLIENT, 'plain', 'args'],
    ['net/minecraft/client/renderer/entity/PlayerRenderer', 'func_229145_a_', '(' + POSE + BUFFERS + 'I' + PLAYER + PART + PART + ')V', 'tail', CLIENT, 'sleeve', 'self'],
    ['net/minecraft/client/renderer/tileentity/ItemStackTileEntityRenderer', 'func_228364_a_', '(' + STACK + POSE + BUFFERS + 'II)V', 'cancel', CLIENT, 'mesh', 'args'],
    ['net/minecraft/client/renderer/ItemRenderer', 'func_229111_a_', '(' + STACK + VIEW + 'Z' + POSE + BUFFERS + 'II' + MODEL + ')V', 'head', CLIENT, 'place', 'args']
];

function sizeOf(type) {
    return type == 'J' || type == 'D' ? 2 : 1;
}

function typesOf(desc) {
    var all = [], i = 1;
    while (desc.charAt(i) != ')') {
        var from = i;
        while (desc.charAt(i) == '[') i++;
        i = desc.charAt(i) == 'L' ? desc.indexOf(';', i) + 1 : i + 1;
        all.push(desc.substring(from, i));
    }
    return all;
}

function loading(type) {
    switch (type.charAt(0)) {
        case 'J': return O.LLOAD;
        case 'F': return O.FLOAD;
        case 'D': return O.DLOAD;
        case 'L': case '[': return O.ALOAD;
        default: return O.ILOAD;
    }
}

function storing(type) {
    return loading(type) + (O.ISTORE - O.ILOAD);
}

function returning(type) {
    switch (type.charAt(0)) {
        case 'V': return O.RETURN;
        case 'J': return O.LRETURN;
        case 'F': return O.FRETURN;
        case 'D': return O.DRETURN;
        case 'L': case '[': return O.ARETURN;
        default: return O.IRETURN;
    }
}

function call(owner, name, desc) {
    return new MethodInsnNode(O.INVOKESTATIC, owner, name, desc, false);
}

function isCall(insn, name, desc) {
    var op = insn.getOpcode();
    return (op == O.INVOKEVIRTUAL || op == O.INVOKESPECIAL) && insn.desc == desc && (insn.name == name || insn.name == ASMAPI.mapMethod(name));
}

function graft(owner, method, g) {
    var types = typesOf(g[2]), back = g[2].substring(g[2].indexOf(')') + 1), code = method.instructions, passes = g[6];
    var list = new InsnList(), takes = '', slot = 1;
    if (passes == 'self') {
        list.add(new VarInsnNode(O.ALOAD, 0));
        takes = 'L' + (g[7] || owner) + ';';
    }
    var last = 1;
    for (var i = 0; i < types.length; i++) {
        last = slot;
        if (passes) {
            list.add(new VarInsnNode(loading(types[i]), slot));
            takes += types[i];
        }
        slot += sizeOf(types[i]);
    }
    var all = code.toArray(), k;
    switch (g[3]) {
        case 'head':
            list.add(call(g[4], g[5], '(' + takes + ')V'));
            code.insert(list);
            return true;
        case 'tail':
            list.add(call(g[4], g[5], '(' + takes + ')V'));
            for (k = all.length - 1; k >= 0; k--) if (all[k].getOpcode() == O.RETURN) {
                code.insertBefore(all[k], list);
                return true;
            }
            return false;
        case 'returns':
            for (k = 0; k < all.length; k++) if (all[k].getOpcode() == O.RETURN) code.insertBefore(all[k], call(g[4], g[5], '()V'));
            return true;
        case 'cancel':
            var stay = new LabelNode();
            list.add(call(g[4], g[5], '(' + takes + ')Z'));
            list.add(new JumpInsnNode(O.IFEQ, stay));
            if (back != 'V') list.add(new InsnNode(O.ICONST_0));
            list.add(new InsnNode(returning(back)));
            list.add(stay);
            code.insert(list);
            return true;
        case 'loot':
            // Without its loot, but it still drops what it wears.
            var usual = new LabelNode();
            list.add(new VarInsnNode(O.ALOAD, 0));
            list.add(call(g[4], g[5], '(Lnet/minecraft/entity/EntityLivingBase;)Z'));
            list.add(new JumpInsnNode(O.IFEQ, usual));
            list.add(new VarInsnNode(O.ALOAD, 0));
            list.add(new VarInsnNode(O.ILOAD, 1));
            list.add(new VarInsnNode(O.ILOAD, 2));
            list.add(new MethodInsnNode(O.INVOKEVIRTUAL, owner, ASMAPI.mapMethod('func_82160_b'), '(ZI)V', false));
            list.add(new InsnNode(O.RETURN));
            list.add(usual);
            code.insert(list);
            return true;
        case 'change':
            var type = types[types.length - 1];
            list.add(call(g[4], g[5], '(' + takes + ')' + type));
            list.add(new VarInsnNode(storing(type), last));
            code.insert(list);
            return true;
        case 'value':
            var none = new LabelNode();
            list.add(call(g[4], g[5], '(' + takes + ')' + back));
            list.add(new InsnNode(O.DUP));
            list.add(new JumpInsnNode(O.IFNULL, none));
            list.add(new InsnNode(O.ARETURN));
            list.add(none);
            list.add(new InsnNode(O.POP));
            code.insert(list);
            return true;
        case 'result':
            for (k = 0; k < all.length; k++) if (all[k].getOpcode() == returning(back)) code.insertBefore(all[k], call(g[4], g[5], '(' + back + ')' + back));
            return true;
        case 'field':
            var field = ASMAPI.mapField(g[7]);
            list.add(new VarInsnNode(O.ALOAD, 0));
            list.add(new InsnNode(O.DUP));
            list.add(new FieldInsnNode(O.GETFIELD, owner, field, g[8]));
            list.add(call(g[4], g[5], '(' + g[8] + ')' + g[8]));
            list.add(new FieldInsnNode(O.PUTFIELD, owner, field, g[8]));
            code.insert(list);
            return true;
        case 'keys':
            var keys = 0;
            for (k = 0; k < all.length; k++) if (isCall(all[k], 'func_151470_d', '()Z')) {
                code.set(all[k], call(g[4], g[5], '(L' + all[k].owner + ';)Z'));
                keys++;
            }
            return keys > 0;
        case 'turn':
            var turns = 0;
            for (k = 0; k < all.length; k++) if (isCall(all[k], 'func_195049_a', '(DD)V')) {
                var slow = new InsnList();
                for (var each = 0; each < 2; each++) {
                    slow.add(call(g[4], g[5], '(D)D'));
                    slow.add(new InsnNode(O.DUP2_X2));
                    slow.add(new InsnNode(O.POP2));
                }
                code.insertBefore(all[k], slow);
                turns++;
            }
            return turns > 0;
    }
    return false;
}

function initializeCoreMod() {
    var classes = {};
    ALL.forEach(function (g) {
        (classes[g[0]] = classes[g[0]] || []).push(g);
    });
    var out = {};
    Object.keys(classes).forEach(function (owner) {
        out['totelumregistries ' + owner] = {
            target: {type: 'CLASS', name: owner.split('/').join('.')},
            transformer: function (node) {
                classes[owner].forEach(function (g) {
                    var name = g[1].indexOf('func_') == 0 ? ASMAPI.mapMethod(g[1]) : g[1];
                    for (var i = 0; i < node.methods.size(); i++) {
                        var m = node.methods.get(i);
                        if (m.desc == g[2] && (m.name == g[1] || m.name == name)) graft(owner, m, g);
                    }
                });
                return node;
            }
        };
    });
    return out;
}
