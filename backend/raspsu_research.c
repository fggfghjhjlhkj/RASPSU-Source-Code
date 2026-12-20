typedef unsigned char   undefined;

typedef unsigned char    byte;
typedef unsigned char    dwfenc;
typedef unsigned int    dword;
typedef unsigned long    qword;
typedef unsigned long    ulong;
typedef unsigned char    undefined1;
typedef unsigned int    undefined4;
typedef unsigned long    undefined8;
typedef unsigned short    word;
typedef struct eh_frame_hdr eh_frame_hdr, *Peh_frame_hdr;

struct eh_frame_hdr {
    byte eh_frame_hdr_version; // Exception Handler Frame Header Version
    dwfenc eh_frame_pointer_encoding; // Exception Handler Frame Pointer Encoding
    dwfenc eh_frame_desc_entry_count_encoding; // Encoding of # of Exception Handler FDEs
    dwfenc eh_frame_table_encoding; // Exception Handler Table Encoding
};

typedef struct fde_table_entry fde_table_entry, *Pfde_table_entry;

struct fde_table_entry {
    dword initial_loc; // Initial Location
    dword data_loc; // Data location
};

typedef ulong size_t;

typedef struct Elf64_Phdr Elf64_Phdr, *PElf64_Phdr;

typedef enum Elf_ProgramHeaderType_AARCH64 {
    PT_NULL=0,
    PT_LOAD=1,
    PT_DYNAMIC=2,
    PT_INTERP=3,
    PT_NOTE=4,
    PT_SHLIB=5,
    PT_PHDR=6,
    PT_TLS=7,
    PT_GNU_EH_FRAME=1685382480,
    PT_GNU_STACK=1685382481,
    PT_GNU_RELRO=1685382482,
    PT_AARCH64_ARCHEXT=1879048192
} Elf_ProgramHeaderType_AARCH64;

struct Elf64_Phdr {
    enum Elf_ProgramHeaderType_AARCH64 p_type;
    dword p_flags;
    qword p_offset;
    qword p_vaddr;
    qword p_paddr;
    qword p_filesz;
    qword p_memsz;
    qword p_align;
};

typedef struct Elf64_Shdr Elf64_Shdr, *PElf64_Shdr;

typedef enum Elf_SectionHeaderType_AARCH64 {
    SHT_NULL=0,
    SHT_PROGBITS=1,
    SHT_SYMTAB=2,
    SHT_STRTAB=3,
    SHT_RELA=4,
    SHT_HASH=5,
    SHT_DYNAMIC=6,
    SHT_NOTE=7,
    SHT_NOBITS=8,
    SHT_REL=9,
    SHT_SHLIB=10,
    SHT_DYNSYM=11,
    SHT_INIT_ARRAY=14,
    SHT_FINI_ARRAY=15,
    SHT_PREINIT_ARRAY=16,
    SHT_GROUP=17,
    SHT_SYMTAB_SHNDX=18,
    SHT_ANDROID_REL=1610612737,
    SHT_ANDROID_RELA=1610612738,
    SHT_GNU_ATTRIBUTES=1879048181,
    SHT_GNU_HASH=1879048182,
    SHT_GNU_LIBLIST=1879048183,
    SHT_CHECKSUM=1879048184,
    SHT_SUNW_move=1879048186,
    SHT_SUNW_COMDAT=1879048187,
    SHT_SUNW_syminfo=1879048188,
    SHT_GNU_verdef=1879048189,
    SHT_GNU_verneed=1879048190,
    SHT_GNU_versym=1879048191,
    SHT_AARCH64_ATTRIBUTES=1879048195
} Elf_SectionHeaderType_AARCH64;

struct Elf64_Shdr {
    dword sh_name;
    enum Elf_SectionHeaderType_AARCH64 sh_type;
    qword sh_flags;
    qword sh_addr;
    qword sh_offset;
    qword sh_size;
    dword sh_link;
    dword sh_info;
    qword sh_addralign;
    qword sh_entsize;
};

typedef struct Elf64_Rela Elf64_Rela, *PElf64_Rela;

struct Elf64_Rela {
    qword r_offset; // location to apply the relocation action
    qword r_info; // the symbol table index and the type of relocation
    qword r_addend; // a constant addend used to compute the relocatable field value
};

typedef struct Elf64_Sym Elf64_Sym, *PElf64_Sym;

struct Elf64_Sym {
    dword st_name;
    byte st_info;
    byte st_other;
    word st_shndx;
    qword st_value;
    qword st_size;
};

typedef struct Elf64_Ehdr Elf64_Ehdr, *PElf64_Ehdr;

struct Elf64_Ehdr {
    byte e_ident_magic_num;
    char e_ident_magic_str[3];
    byte e_ident_class;
    byte e_ident_data;
    byte e_ident_version;
    byte e_ident_osabi;
    byte e_ident_abiversion;
    byte e_ident_pad[7];
    word e_type;
    word e_machine;
    dword e_version;
    qword e_entry;
    qword e_phoff;
    qword e_shoff;
    dword e_flags;
    word e_ehsize;
    word e_phentsize;
    word e_phnum;
    word e_shentsize;
    word e_shnum;
    word e_shstrndx;
};

typedef struct Elf64_Dyn_AARCH64 Elf64_Dyn_AARCH64, *PElf64_Dyn_AARCH64;

typedef enum Elf64_DynTag_AARCH64 {
    DT_NULL=0,
    DT_NEEDED=1,
    DT_PLTRELSZ=2,
    DT_PLTGOT=3,
    DT_HASH=4,
    DT_STRTAB=5,
    DT_SYMTAB=6,
    DT_RELA=7,
    DT_RELASZ=8,
    DT_RELAENT=9,
    DT_STRSZ=10,
    DT_SYMENT=11,
    DT_INIT=12,
    DT_FINI=13,
    DT_SONAME=14,
    DT_RPATH=15,
    DT_SYMBOLIC=16,
    DT_REL=17,
    DT_RELSZ=18,
    DT_RELENT=19,
    DT_PLTREL=20,
    DT_DEBUG=21,
    DT_TEXTREL=22,
    DT_JMPREL=23,
    DT_BIND_NOW=24,
    DT_INIT_ARRAY=25,
    DT_FINI_ARRAY=26,
    DT_INIT_ARRAYSZ=27,
    DT_FINI_ARRAYSZ=28,
    DT_RUNPATH=29,
    DT_FLAGS=30,
    DT_PREINIT_ARRAY=32,
    DT_PREINIT_ARRAYSZ=33,
    DT_RELRSZ=35,
    DT_RELR=36,
    DT_RELRENT=37,
    DT_ANDROID_REL=1610612751,
    DT_ANDROID_RELSZ=1610612752,
    DT_ANDROID_RELA=1610612753,
    DT_ANDROID_RELASZ=1610612754,
    DT_ANDROID_RELR=1879040000,
    DT_ANDROID_RELRSZ=1879040001,
    DT_ANDROID_RELRENT=1879040003,
    DT_GNU_PRELINKED=1879047669,
    DT_GNU_CONFLICTSZ=1879047670,
    DT_GNU_LIBLISTSZ=1879047671,
    DT_CHECKSUM=1879047672,
    DT_PLTPADSZ=1879047673,
    DT_MOVEENT=1879047674,
    DT_MOVESZ=1879047675,
    DT_FEATURE_1=1879047676,
    DT_POSFLAG_1=1879047677,
    DT_SYMINSZ=1879047678,
    DT_SYMINENT=1879047679,
    DT_GNU_XHASH=1879047924,
    DT_GNU_HASH=1879047925,
    DT_TLSDESC_PLT=1879047926,
    DT_TLSDESC_GOT=1879047927,
    DT_GNU_CONFLICT=1879047928,
    DT_GNU_LIBLIST=1879047929,
    DT_CONFIG=1879047930,
    DT_DEPAUDIT=1879047931,
    DT_AUDIT=1879047932,
    DT_PLTPAD=1879047933,
    DT_MOVETAB=1879047934,
    DT_SYMINFO=1879047935,
    DT_VERSYM=1879048176,
    DT_RELACOUNT=1879048185,
    DT_RELCOUNT=1879048186,
    DT_FLAGS_1=1879048187,
    DT_VERDEF=1879048188,
    DT_VERDEFNUM=1879048189,
    DT_VERNEED=1879048190,
    DT_VERNEEDNUM=1879048191,
    DT_AUXILIARY=2147483645,
    DT_FILTER=2147483647
} Elf64_DynTag_AARCH64;

struct Elf64_Dyn_AARCH64 {
    enum Elf64_DynTag_AARCH64 d_tag;
    qword d_val;
};

typedef struct ElfNote_8_132 ElfNote_8_132, *PElfNote_8_132;

struct ElfNote_8_132 {
    dword namesz; // Length of name field
    dword descsz; // Length of description field
    dword type; // Vendor specific type
    char name[8]; // Vendor name
    byte description[132]; // Blob value
};

typedef void *__gnuc_va_list;



pointer __dso_handle;
undefined __atexit_handler_wrapper;
undefined UNK_00101392;
undefined DAT_0010117a;
undefined DAT_001011fd;
undefined *PROFILES;
undefined DAT_00100f07;
undefined *PTR_s_eureka_0010afb8;
undefined *PTR_s_hollywood_0010b008;
pointer PTR_s_seacliff_0010b058;
undefined DAT_00100fa0;

void __on_dlclose(void)

{
  __cxa_finalize(&__dso_handle);
  return;
}



void __emutls_unregister_key(void)

{
  return;
}



void __on_dlclose_late(void)

{
  __emutls_unregister_key();
  return;
}



void __atexit_handler_wrapper(code *UNRECOVERED_JUMPTABLE)

{
  if (UNRECOVERED_JUMPTABLE != (code *)0x0) {
                    // WARNING: Could not recover jumptable at 0x0010580c. Too many branches
                    // WARNING: Treating indirect jump as call
    (*UNRECOVERED_JUMPTABLE)();
    return;
  }
  return;
}



int atexit(__func *__func)

{
  int iVar1;
  
  iVar1 = __cxa_atexit(__atexit_handler_wrapper,__func,&__dso_handle);
  return iVar1;
}



int pthread_atfork(__prepare *__prepare,__parent *__parent,__child *__child)

{
  int iVar1;
  
  iVar1 = __register_atfork((int)__prepare,__parent,__child,&__dso_handle);
  return iVar1;
}



undefined8 Java_com_raspsu_app_research_ResearchNative_nativeAbi(void)

{
  return 0x10000;
}



undefined8 Java_com_raspsu_app_research_ResearchNative_nativeInit(void)

{
  __android_log_print(4,"RASPSU_Research","init ok abi=0x%x profiles=%d",0x10000,4);
  return 0x10000;
}



void Java_com_raspsu_app_research_ResearchNative_nativeVersion(long *param_1)

{
                    // WARNING: Could not recover jumptable at 0x0010588c. Too many branches
                    // WARNING: Treating indirect jump as call
  (**(code **)(*param_1 + 0x538))(param_1,&UNK_00101392);
  return;
}



long Java_com_raspsu_app_research_ResearchNative_nativeProfiles(long *param_1)

{
  long lVar1;
  long lVar2;
  long lVar3;
  ulong uVar4;
  undefined1 *puVar5;
  undefined1 auStack_806c [32768];
  int local_6c;
  long local_68;
  
  lVar1 = tpidr_el0;
  local_68 = *(long *)(lVar1 + 0x28);
  local_6c = 0;
  rp_add(auStack_806c,"count=%d",4);
  rp_add(auStack_806c,"profile=%s|%s|%s|%s|%s|%d|%s|%s|%s","panther","Quest 3S",
         "Snapdragon XR2 Gen 2","5.10.252","Android 14",0x22,"4183210024500610","verified",
         "HorizonOS 2.10.0; reference build profile, incremental 4183210024500610, kernel 5.10.252-g3da587732ff5"
        );
  rp_add(auStack_806c,"profile=%s|%s|%s|%s|%s|%d|%s|%s|%s","eureka","Quest 3","Snapdragon XR2 Gen 2"
         ,"5.10.252","Android 14",0x22,"53145330037100520","verified",
         "Reference build profile, incremental 53145330037100520, kernel 5.10.252");
  rp_add(auStack_806c,"profile=%s|%s|%s|%s|%s|%d|%s|%s|%s","hollywood","Quest 2","Snapdragon XR2",
         "4.19.325","Android 10",0x1d,&DAT_0010117a,"documented",
         "Documented target, kernel 4.19.325-cip132; no validated offset profile in the reference research build"
        );
  rp_add(auStack_806c,"profile=%s|%s|%s|%s|%s|%d|%s|%s|%s","seacliff","Quest Pro","Snapdragon XR2+",
         "4.19.325","Android 11",0x1e,&DAT_0010117a,"documented",
         "Documented target, kernel 4.19.325-cip132; no validated offset profile in the reference research build"
        );
  lVar2 = (**(code **)(*param_1 + 0x30))(param_1,"java/lang/String");
  if (lVar2 == 0) {
LAB_00105ae4:
    lVar2 = 0;
  }
  else {
    lVar2 = (**(code **)(*param_1 + 0x560))(param_1,local_6c,lVar2,0);
    if ((lVar2 != 0) && (0 < local_6c)) {
      uVar4 = 0;
      puVar5 = auStack_806c;
      do {
        lVar3 = (**(code **)(*param_1 + 0x538))(param_1,puVar5);
        if (lVar3 == 0) goto LAB_00105ae4;
        (**(code **)(*param_1 + 0x570))(param_1,lVar2,uVar4 & 0xffffffff,lVar3);
        (**(code **)(*param_1 + 0xb8))(param_1,lVar3);
        uVar4 = uVar4 + 1;
        puVar5 = puVar5 + 0x100;
      } while ((long)uVar4 < (long)local_6c);
    }
  }
  if (*(long *)(lVar1 + 0x28) != local_68) {
                    // WARNING: Subroutine does not return
    __stack_chk_fail();
  }
  return lVar2;
}



void rp_add(ulong param_1,char *param_2,undefined8 param_3,undefined8 param_4,undefined8 param_5,
           undefined8 param_6,undefined8 param_7,undefined8 param_8)

{
  int *piVar1;
  long lVar2;
  uint uVar3;
  undefined8 local_b0;
  undefined8 uStack_a8;
  undefined8 local_a0;
  undefined8 uStack_98;
  undefined8 local_90;
  undefined8 uStack_88;
  undefined1 *local_60;
  undefined1 *puStack_58;
  undefined8 *puStack_50;
  undefined8 uStack_48;
  long local_38;
  
  piVar1 = (int *)(param_1 + 0x8000);
  lVar2 = tpidr_el0;
  local_38 = *(long *)(lVar2 + 0x28);
  local_b0 = param_3;
  uStack_a8 = param_4;
  local_a0 = param_5;
  uStack_98 = param_6;
  local_90 = param_7;
  uStack_88 = param_8;
  if (*piVar1 < 0x80) {
    puStack_58 = &stack0xffffffffffffff80;
    puStack_50 = &local_b0;
    uStack_48 = 0xffffff80ffffffd0;
    local_60 = (undefined1 *)register0x00000008;
    uVar3 = vsnprintf((char *)(param_1 + (long)*piVar1 * 0x100),0x100,param_2,&local_60);
    param_1 = (ulong)uVar3;
    *piVar1 = *piVar1 + 1;
  }
  if (*(long *)(lVar2 + 0x28) == local_38) {
    return;
  }
                    // WARNING: Subroutine does not return
  __stack_chk_fail(param_1);
}



// WARNING: Restarted to delay deadcode elimination for space: stack

long Java_com_raspsu_app_research_ResearchNative_nativeAssess
               (long *param_1,undefined8 param_2,long param_3,long param_4,long param_5,long param_6
               ,int param_7,long param_8)

{
  byte bVar1;
  uint uVar2;
  undefined *puVar3;
  byte bVar4;
  byte bVar5;
  byte bVar6;
  long lVar7;
  bool bVar8;
  bool bVar9;
  int iVar10;
  int iVar11;
  int iVar12;
  long lVar13;
  long lVar14;
  ulong *puVar15;
  size_t __n;
  char *pcVar16;
  char *pcVar17;
  uint uVar18;
  uint uVar19;
  byte *pbVar20;
  byte *pbVar21;
  ulong *puVar22;
  char *pcVar23;
  uint uVar24;
  byte *pbVar25;
  undefined **ppuVar26;
  ulong uVar27;
  uint uVar28;
  undefined1 *puVar29;
  int iVar30;
  uint local_8304;
  char *local_82d8;
  ulong *local_82d0;
  undefined1 auStack_82c4 [32768];
  int local_2c4;
  ulong local_2c0 [24];
  ulong local_200 [12];
  ulong local_1a0 [16];
  ulong local_120 [13];
  byte local_b8 [64];
  long local_78;
  
  lVar7 = tpidr_el0;
  local_78 = *(long *)(lVar7 + 0x28);
  local_b8[0x38] = 0;
  local_b8[0x39] = 0;
  local_b8[0x3a] = 0;
  local_b8[0x3b] = 0;
  local_b8[0x3c] = 0;
  local_b8[0x3d] = 0;
  local_b8[0x3e] = 0;
  local_b8[0x3f] = 0;
  local_b8[0x31] = 0;
  local_b8[0x32] = 0;
  local_b8[0x33] = 0;
  local_b8[0x34] = 0;
  local_b8[0x35] = 0;
  local_b8[0x36] = 0;
  local_b8[0x37] = 0;
  local_b8[0x29] = 0;
  local_b8[0x2a] = 0;
  local_b8[0x2b] = 0;
  local_b8[0x2c] = 0;
  local_b8[0x2d] = 0;
  local_b8[0x2e] = 0;
  local_b8[0x2f] = 0;
  local_b8[0x30] = 0;
  local_b8[0x21] = 0;
  local_b8[0x22] = 0;
  local_b8[0x23] = 0;
  local_b8[0x24] = 0;
  local_b8[0x25] = 0;
  local_b8[0x26] = 0;
  local_b8[0x27] = 0;
  local_b8[0x28] = 0;
  local_b8[0x19] = 0;
  local_b8[0x1a] = 0;
  local_b8[0x1b] = 0;
  local_b8[0x1c] = 0;
  local_b8[0x1d] = 0;
  local_b8[0x1e] = 0;
  local_b8[0x1f] = 0;
  local_b8[0x20] = 0;
  local_b8[0x11] = 0;
  local_b8[0x12] = 0;
  local_b8[0x13] = 0;
  local_b8[0x14] = 0;
  local_b8[0x15] = 0;
  local_b8[0x16] = 0;
  local_b8[0x17] = 0;
  local_b8[0x18] = 0;
  local_b8[9] = 0;
  local_b8[10] = 0;
  local_b8[0xb] = 0;
  local_b8[0xc] = 0;
  local_b8[0xd] = 0;
  local_b8[0xe] = 0;
  local_b8[0xf] = 0;
  local_b8[0x10] = 0;
  local_b8[1] = 0;
  local_b8[2] = 0;
  local_b8[3] = 0;
  local_b8[4] = 0;
  local_b8[5] = 0;
  local_b8[6] = 0;
  local_b8[7] = 0;
  local_b8[8] = 0;
  local_2c0[1] = 0;
  local_2c0[0] = 0;
  local_2c0[3] = 0;
  local_2c0[2] = 0;
  local_2c0[5] = 0;
  local_2c0[4] = 0;
  local_2c0[7] = 0;
  local_2c0[6] = 0;
  local_2c0[9] = 0;
  local_2c0[8] = 0;
  local_2c0[0xb] = 0;
  local_2c0[10] = 0;
  local_2c0[0xd] = 0;
  local_2c0[0xc] = 0;
  local_2c0[0xf] = 0;
  local_2c0[0xe] = 0;
  local_2c0[0x11] = 0;
  local_2c0[0x10] = 0;
  local_2c0[0x13] = 0;
  local_2c0[0x12] = 0;
  local_2c0[0x15] = 0;
  local_2c0[0x14] = 0;
  local_2c0[0x17] = 0;
  local_2c0[0x16] = 0;
  local_200[1] = 0;
  local_200[0] = 0;
  local_200[3] = 0;
  local_200[2] = 0;
  local_200[5] = 0;
  local_200[4] = 0;
  local_200[7] = 0;
  local_200[6] = 0;
  local_200[9] = 0;
  local_200[8] = 0;
  local_200[0xb] = 0;
  local_200[10] = 0;
  local_1a0[1] = 0;
  local_1a0[0] = 0;
  local_1a0[3] = 0;
  local_1a0[2] = 0;
  local_1a0[5] = 0;
  local_1a0[4] = 0;
  local_1a0[7] = 0;
  local_1a0[6] = 0;
  local_1a0[9] = 0;
  local_1a0[8] = 0;
  local_1a0[0xb] = 0;
  local_1a0[10] = 0;
  local_1a0[0xd] = 0;
  local_1a0[0xc] = 0;
  local_1a0[0xf] = 0;
  local_1a0[0xe] = 0;
  local_120[1] = 0;
  local_120[0] = 0;
  local_120[3] = 0;
  local_120[2] = 0;
  local_120[5] = 0;
  local_120[4] = 0;
  local_120[7] = 0;
  local_120[6] = 0;
  local_120[9] = 0;
  local_120[8] = 0;
  local_120[0xb] = 0;
  local_120[10] = 0;
  local_b8[0] = 0;
  if ((param_3 != 0) && (lVar13 = (**(code **)(*param_1 + 0x548))(param_1,param_3,0), lVar13 != 0))
  {
    snprintf((char *)local_b8,0x40,(char *)0x40);
    (**(code **)(*param_1 + 0x550))(param_1,param_3,lVar13);
  }
  local_120[0] = local_120[0] & 0xffffffffffffff00;
  if ((param_4 != 0) && (lVar13 = (**(code **)(*param_1 + 0x548))(param_1,param_4,0), lVar13 != 0))
  {
    snprintf((char *)local_120,0x60,(char *)0x60);
    (**(code **)(*param_1 + 0x550))(param_1,param_4,lVar13);
  }
  local_1a0[0] = local_1a0[0] & 0xffffffffffffff00;
  if ((param_5 != 0) && (lVar13 = (**(code **)(*param_1 + 0x548))(param_1,param_5,0), lVar13 != 0))
  {
    snprintf((char *)local_1a0,0x80,(char *)0x80);
    (**(code **)(*param_1 + 0x550))(param_1,param_5,lVar13);
  }
  local_200[0] = local_200[0] & 0xffffffffffffff00;
  if ((param_6 != 0) && (lVar13 = (**(code **)(*param_1 + 0x548))(param_1,param_6,0), lVar13 != 0))
  {
    snprintf((char *)local_200,0x60,(char *)0x60);
    (**(code **)(*param_1 + 0x550))(param_1,param_6,lVar13);
  }
  local_2c0[0] = local_2c0[0] & 0xffffffffffffff00;
  if ((param_8 != 0) && (lVar13 = (**(code **)(*param_1 + 0x548))(param_1,param_8,0), lVar13 != 0))
  {
    snprintf((char *)local_2c0,0xc0,(char *)0xc0);
    (**(code **)(*param_1 + 0x550))(param_1,param_8,lVar13);
  }
  pbVar21 = local_b8;
  if (local_b8[0] != 0) {
    pbVar20 = pbVar21;
    pbVar25 = (byte *)((ulong)pbVar21 | 1);
    bVar4 = local_b8[0];
    do {
      pbVar21 = pbVar20;
      if (((0x1f < bVar4) && (bVar4 != 0x7c)) && (bVar4 != 0x7f)) {
        pbVar21 = pbVar20 + 1;
        *pbVar20 = bVar4;
      }
      bVar4 = *pbVar25;
      pbVar20 = pbVar21;
      pbVar25 = pbVar25 + 1;
    } while (bVar4 != 0);
  }
  *pbVar21 = 0;
  puVar22 = local_120;
  if ((byte)local_120[0] != 0) {
    puVar15 = puVar22;
    pbVar21 = (byte *)((ulong)puVar22 | 1);
    bVar4 = (byte)local_120[0];
    do {
      puVar22 = puVar15;
      if (((0x1f < bVar4) && (bVar4 != 0x7c)) && (bVar4 != 0x7f)) {
        puVar22 = (ulong *)((long)puVar15 + 1);
        *(byte *)puVar15 = bVar4;
      }
      bVar4 = *pbVar21;
      puVar15 = puVar22;
      pbVar21 = pbVar21 + 1;
    } while (bVar4 != 0);
  }
  *(byte *)puVar22 = 0;
  puVar22 = local_1a0;
  if ((byte)local_1a0[0] != 0) {
    puVar15 = puVar22;
    pbVar21 = (byte *)((ulong)puVar22 | 1);
    bVar4 = (byte)local_1a0[0];
    do {
      puVar22 = puVar15;
      if (((0x1f < bVar4) && (bVar4 != 0x7c)) && (bVar4 != 0x7f)) {
        puVar22 = (ulong *)((long)puVar15 + 1);
        *(byte *)puVar15 = bVar4;
      }
      bVar4 = *pbVar21;
      puVar15 = puVar22;
      pbVar21 = pbVar21 + 1;
    } while (bVar4 != 0);
  }
  *(byte *)puVar22 = 0;
  puVar22 = local_200;
  if ((byte)local_200[0] != 0) {
    puVar15 = puVar22;
    pbVar21 = (byte *)((ulong)puVar22 | 1);
    bVar4 = (byte)local_200[0];
    do {
      puVar22 = puVar15;
      if (((0x1f < bVar4) && (bVar4 != 0x7c)) && (bVar4 != 0x7f)) {
        puVar22 = (ulong *)((long)puVar15 + 1);
        *(byte *)puVar15 = bVar4;
      }
      bVar4 = *pbVar21;
      puVar15 = puVar22;
      pbVar21 = pbVar21 + 1;
    } while (bVar4 != 0);
  }
  *(byte *)puVar22 = 0;
  puVar22 = local_2c0;
  if ((byte)local_2c0[0] != 0) {
    puVar15 = puVar22;
    pbVar21 = (byte *)((ulong)puVar22 | 1);
    bVar4 = (byte)local_2c0[0];
    do {
      puVar22 = puVar15;
      if (((0x1f < bVar4) && (bVar4 != 0x7c)) && (bVar4 != 0x7f)) {
        puVar22 = (ulong *)((long)puVar15 + 1);
        *(byte *)puVar15 = bVar4;
      }
      bVar4 = *pbVar21;
      puVar15 = puVar22;
      pbVar21 = pbVar21 + 1;
    } while (bVar4 != 0);
  }
  bVar4 = local_b8[0];
  *(byte *)puVar22 = 0;
  if (bVar4 == 0) {
LAB_00106024:
    bVar6 = (byte)local_120[0];
    uVar24 = (uint)(byte)local_120[0];
    if (uVar24 != 0) {
      iVar10 = strcasecmp((char *)local_120,"Quest 3S");
      if (iVar10 == 0) {
        lVar13 = 0;
      }
      else {
        iVar10 = strcasecmp((char *)local_120,"Quest 3");
        if (iVar10 == 0) {
          lVar13 = 1;
        }
        else {
          iVar10 = strcasecmp((char *)local_120,"Quest 2");
          if (iVar10 == 0) {
            lVar13 = 2;
          }
          else {
            iVar10 = strcasecmp((char *)local_120,"Quest Pro");
            if (iVar10 != 0) {
              pbVar21 = (byte *)((ulong)local_120 | 2);
              local_2c4 = 0;
              pcVar16 = "UNSUPPORTED";
              do {
                uVar28 = uVar24 | 0x20;
                if (0x19 < uVar24 - 0x41) {
                  uVar28 = uVar24;
                }
                if (uVar28 == 0x71) {
                  bVar5 = pbVar21[-1];
                  if (bVar5 != 0) {
                    bVar1 = bVar5 | 0x20;
                    if (0x19 < bVar5 - 0x41) {
                      bVar1 = bVar5;
                    }
                    if (bVar1 == 0x75) {
                      bVar5 = *pbVar21;
                      if (bVar5 != 0) {
                        bVar1 = bVar5 | 0x20;
                        if (0x19 < bVar5 - 0x41) {
                          bVar1 = bVar5;
                        }
                        if (bVar1 == 0x65) {
                          bVar5 = pbVar21[1];
                          if (bVar5 != 0) {
                            bVar1 = bVar5 | 0x20;
                            if (0x19 < bVar5 - 0x41) {
                              bVar1 = bVar5;
                            }
                            if (bVar1 == 0x73) {
                              bVar5 = pbVar21[2];
                              if (bVar5 != 0) {
                                bVar1 = bVar5 | 0x20;
                                if (0x19 < bVar5 - 0x41) {
                                  bVar1 = bVar5;
                                }
                                pcVar17 = 
                                "note=Codename and model are not in the compatibility database.";
                                pcVar23 = "Unsupported Quest firmware";
                                if (bVar1 == 0x74) goto LAB_00106288;
                              }
                            }
                          }
                        }
                      }
                    }
                  }
                }
                uVar24 = (uint)pbVar21[-1];
                pbVar21 = pbVar21 + 1;
              } while (uVar24 != 0);
              if (bVar6 != 0) {
                pbVar21 = (byte *)((ulong)local_120 | 2);
                pcVar16 = "UNSUPPORTED";
                do {
                  uVar28 = (uint)bVar6;
                  uVar24 = uVar28 | 0x20;
                  if (0x19 < uVar28 - 0x41) {
                    uVar24 = uVar28;
                  }
                  if (uVar24 == 0x6f) {
                    bVar6 = pbVar21[-1];
                    if (bVar6 != 0) {
                      bVar5 = bVar6 | 0x20;
                      if (0x19 < bVar6 - 0x41) {
                        bVar5 = bVar6;
                      }
                      if (bVar5 == 99) {
                        bVar6 = *pbVar21;
                        if (bVar6 != 0) {
                          bVar5 = bVar6 | 0x20;
                          if (0x19 < bVar6 - 0x41) {
                            bVar5 = bVar6;
                          }
                          if (bVar5 == 0x75) {
                            bVar6 = pbVar21[1];
                            if (bVar6 != 0) {
                              bVar5 = bVar6 | 0x20;
                              if (0x19 < bVar6 - 0x41) {
                                bVar5 = bVar6;
                              }
                              if (bVar5 == 0x6c) {
                                bVar6 = pbVar21[2];
                                if (bVar6 != 0) {
                                  bVar5 = bVar6 | 0x20;
                                  if (0x19 < bVar6 - 0x41) {
                                    bVar5 = bVar6;
                                  }
                                  if (bVar5 == 0x75) {
                                    bVar6 = pbVar21[3];
                                    if (bVar6 != 0) {
                                      bVar5 = bVar6 | 0x20;
                                      if (0x19 < bVar6 - 0x41) {
                                        bVar5 = bVar6;
                                      }
                                      pcVar17 = 
                                      "note=Codename and model are not in the compatibility database."
                                      ;
                                      pcVar23 = "Unsupported Quest firmware";
                                      if (bVar5 == 0x73) goto LAB_00106288;
                                    }
                                  }
                                }
                              }
                            }
                          }
                        }
                      }
                    }
                  }
                  bVar6 = pbVar21[-1];
                  pbVar21 = pbVar21 + 1;
                } while (bVar6 != 0);
              }
              goto LAB_00106170;
            }
            lVar13 = 3;
          }
        }
      }
      ppuVar26 = &PROFILES + lVar13 * 10;
      goto LAB_00106678;
    }
LAB_00106170:
    local_2c4 = 0;
    if (bVar4 != 0) {
      pbVar21 = (byte *)((ulong)local_b8 | 2);
      pcVar16 = "UNSUPPORTED";
      do {
        uVar28 = (uint)bVar4;
        uVar24 = uVar28 | 0x20;
        if (0x19 < uVar28 - 0x41) {
          uVar24 = uVar28;
        }
        if (uVar24 == 0x71) {
          bVar4 = pbVar21[-1];
          if (bVar4 != 0) {
            bVar6 = bVar4 | 0x20;
            if (0x19 < bVar4 - 0x41) {
              bVar6 = bVar4;
            }
            if (bVar6 == 0x75) {
              bVar4 = *pbVar21;
              if (bVar4 != 0) {
                bVar6 = bVar4 | 0x20;
                if (0x19 < bVar4 - 0x41) {
                  bVar6 = bVar4;
                }
                if (bVar6 == 0x65) {
                  bVar4 = pbVar21[1];
                  if (bVar4 != 0) {
                    bVar6 = bVar4 | 0x20;
                    if (0x19 < bVar4 - 0x41) {
                      bVar6 = bVar4;
                    }
                    if (bVar6 == 0x73) {
                      bVar4 = pbVar21[2];
                      if (bVar4 != 0) {
                        bVar6 = bVar4 | 0x20;
                        if (0x19 < bVar4 - 0x41) {
                          bVar6 = bVar4;
                        }
                        pcVar17 = "note=Codename and model are not in the compatibility database.";
                        pcVar23 = "Unsupported Quest firmware";
                        if (bVar6 == 0x74) goto LAB_00106288;
                      }
                    }
                  }
                }
              }
            }
          }
        }
        bVar4 = pbVar21[-1];
        pbVar21 = pbVar21 + 1;
      } while (bVar4 != 0);
    }
    iVar10 = icontains(local_2c0,"quest");
    if ((iVar10 == 0) && (iVar10 = icontains(local_2c0,"oculus"), iVar10 == 0)) {
      iVar10 = icontains(local_2c0,"panther");
      pcVar16 = "UNSUPPORTED";
      pcVar17 = "note=Codename and model are not in the compatibility database.";
      pcVar23 = "Unsupported Quest firmware";
      if (iVar10 == 0) {
        iVar10 = icontains(local_2c0,"eureka","UNSUPPORTED");
        pcVar16 = "NON_QUEST";
        if (iVar10 != 0) {
          pcVar16 = "UNSUPPORTED";
        }
        pcVar17 = "note=Device is not a Meta Quest target in the compatibility database.";
        pcVar23 = "Non-Quest device";
        if (iVar10 != 0) {
          pcVar17 = "note=Codename and model are not in the compatibility database.";
          pcVar23 = "Unsupported Quest firmware";
        }
      }
    }
    else {
      pcVar16 = "UNSUPPORTED";
      pcVar17 = "note=Codename and model are not in the compatibility database.";
      pcVar23 = "Unsupported Quest firmware";
    }
LAB_00106288:
    rp_add(auStack_82c4,"verdict=%s",pcVar16);
    rp_add(auStack_82c4,"verdict_title=%s",pcVar23);
    pcVar16 = "unknown";
    pbVar21 = (byte *)pcVar16;
    if (local_b8[0] != 0) {
      pbVar21 = local_b8;
    }
    rp_add(auStack_82c4,"device_codename=%s",pbVar21);
    puVar22 = (ulong *)pcVar16;
    if ((byte)local_120[0] != '\0') {
      puVar22 = local_120;
    }
    rp_add(auStack_82c4,"device_model=%s",puVar22);
    rp_add(auStack_82c4,"matched_codename=none");
    rp_add(auStack_82c4,"profile_model=none");
    rp_add(auStack_82c4,"profile_soc=none");
    rp_add(auStack_82c4,"profile_kernel=none");
    rp_add(auStack_82c4,"profile_android=none");
    rp_add(auStack_82c4,"profile_api=-1");
    rp_add(auStack_82c4,"profile_incremental=none");
    if ((byte)local_1a0[0] != '\0') {
      pcVar16 = (char *)local_1a0;
    }
    rp_add(auStack_82c4,"kernel_detected=%s",pcVar16);
    rp_add(auStack_82c4,"kernel_series_match=no");
    rp_add(auStack_82c4,"kernel_prefix_match=no");
    rp_add(auStack_82c4,"api_match=no");
    rp_add(auStack_82c4,"build_tested=no");
    rp_add(auStack_82c4,"reference_status=none");
    rp_add(auStack_82c4,"confidence=0");
    rp_add(auStack_82c4,pcVar17);
    rp_add(auStack_82c4,"note=Read-only diagnostics still run; no compatibility is claimed.");
    lVar13 = (**(code **)(*param_1 + 0x30))(param_1,"java/lang/String");
    if (lVar13 != 0) {
      lVar13 = (**(code **)(*param_1 + 0x560))(param_1,local_2c4,lVar13,0);
      if ((lVar13 != 0) && (0 < local_2c4)) {
        uVar27 = 0;
        puVar29 = auStack_82c4;
        do {
          lVar14 = (**(code **)(*param_1 + 0x538))(param_1,puVar29);
          if (lVar14 == 0) goto LAB_00106ce4;
          (**(code **)(*param_1 + 0x570))(param_1,lVar13,uVar27 & 0xffffffff,lVar14);
          (**(code **)(*param_1 + 0xb8))(param_1,lVar14);
          uVar27 = uVar27 + 1;
          puVar29 = puVar29 + 0x100;
        } while ((long)uVar27 < (long)local_2c4);
      }
      goto LAB_00106ce8;
    }
  }
  else {
    iVar10 = strcasecmp((char *)local_b8,"panther");
    if (iVar10 == 0) {
      ppuVar26 = &PROFILES;
    }
    else {
      iVar10 = strcasecmp((char *)local_b8,"eureka");
      if (iVar10 == 0) {
        ppuVar26 = &PTR_s_eureka_0010afb8;
      }
      else {
        iVar10 = strcasecmp((char *)local_b8,"hollywood");
        if (iVar10 == 0) {
          ppuVar26 = &PTR_s_hollywood_0010b008;
        }
        else {
          iVar10 = strcasecmp((char *)local_b8,"seacliff");
          if (iVar10 != 0) goto LAB_00106024;
          ppuVar26 = &PTR_s_seacliff_0010b058;
        }
      }
    }
LAB_00106678:
    puVar22 = (ulong *)ppuVar26[3];
    local_2c4 = 0;
    puVar15 = (ulong *)__strchr_chk(local_1a0,0x2e,0x80);
    iVar10 = -1;
    iVar30 = -1;
    if ((puVar15 != (ulong *)0x0) && (puVar15 != local_1a0)) {
      local_82d0 = (ulong *)0x0;
      lVar13 = strtol((char *)local_1a0,(char **)&local_82d0,10);
      if (local_82d0 == puVar15) {
        local_82d8 = (char *)0x0;
        lVar14 = strtol((char *)((long)puVar15 + 1),&local_82d8,10);
        iVar10 = (int)lVar13;
        iVar30 = (int)lVar14;
        if (local_82d8 == (char *)((long)puVar15 + 1)) {
          iVar10 = -1;
          iVar30 = -1;
        }
      }
    }
    puVar15 = (ulong *)strchr((char *)puVar22,0x2e);
    uVar24 = 0;
    if (puVar15 == (ulong *)0x0) {
LAB_00106804:
      uVar24 = 0;
      uVar28 = 0;
    }
    else {
      uVar28 = 0;
      if (puVar15 != puVar22) {
        local_82d0 = (ulong *)0x0;
        lVar13 = strtol((char *)puVar22,(char **)&local_82d0,10);
        if (local_82d0 == puVar15) {
          local_82d8 = (char *)0x0;
          lVar14 = strtol((char *)((long)puVar15 + 1),&local_82d8,10);
          uVar24 = 0;
          iVar12 = (int)lVar13;
          iVar11 = (int)lVar14;
          if (local_82d8 == (char *)((long)puVar15 + 1)) {
            iVar12 = -1;
            iVar11 = -1;
          }
          if ((iVar12 < 0) || (iVar10 != iVar12)) goto LAB_00106804;
          uVar28 = 0;
          if (iVar30 != iVar11) goto LAB_00106814;
          pcVar16 = ppuVar26[4];
          __n = strlen(pcVar16);
          if (__n == 0) {
LAB_0010680c:
            uVar28 = 0;
          }
          else {
            iVar10 = strncmp((char *)local_1a0,pcVar16,__n);
            if ((iVar10 != 0) || (0x2e < *(byte *)((long)local_1a0 + __n))) goto LAB_0010680c;
            uVar28 = (uint)(0x680100000001 >> ((ulong)*(byte *)((long)local_1a0 + __n) & 0x3f)) & 1;
          }
          uVar24 = 1;
        }
        else {
          uVar24 = 0;
          uVar28 = 0;
        }
      }
    }
LAB_00106814:
    iVar10 = *(int *)(ppuVar26 + 8);
    iVar30 = *(int *)(ppuVar26 + 6);
    if (iVar10 == 0) {
      uVar18 = 0x2d;
      if (uVar24 == 0) {
        uVar18 = 0x19;
      }
      uVar19 = 0x41;
      if (uVar28 == 0) {
        uVar19 = uVar18;
      }
      bVar8 = false;
      pcVar16 = "Research profile only";
      pcVar17 = "RESEARCH_ONLY";
      local_8304 = uVar19 + 0xf;
      if (iVar30 != param_7) {
        local_8304 = uVar19;
      }
      if (0x36 < local_8304) {
        local_8304 = 0x37;
      }
      pcVar23 = "documented";
    }
    else {
      if (*ppuVar26[7] == '\0') {
        uVar18 = 0x2d;
        if (uVar24 == 0) {
          uVar18 = 0x19;
        }
        uVar19 = 0x41;
        if (uVar28 == 0) {
          uVar19 = uVar18;
        }
        bVar8 = false;
        bVar9 = iVar30 == param_7;
        local_8304 = uVar19 + 0xf;
      }
      else {
        iVar12 = strcmp((char *)local_200,ppuVar26[7]);
        uVar18 = 0x2d;
        if (uVar24 == 0) {
          uVar18 = 0x19;
        }
        uVar2 = 0x41;
        if (uVar28 == 0) {
          uVar2 = uVar18;
        }
        uVar19 = uVar2 + 0xf;
        if (iVar30 != param_7) {
          uVar19 = uVar2;
        }
        bVar9 = iVar12 == 0;
        local_8304 = uVar19 + 0x14;
        bVar8 = bVar9;
      }
      if (!bVar9) {
        local_8304 = uVar19;
      }
      pcVar16 = "Unsupported kernel release";
      pcVar17 = "UNSUPPORTED_KERNEL";
      if (uVar24 == 0) {
        pcVar16 = "Unsupported firmware";
        pcVar17 = "UNSUPPORTED";
      }
      if ((uVar24 & uVar28) == 1) {
        pcVar17 = "PROFILE_MATCH";
        pcVar16 = "Documented profile match";
        if (!(bool)(bVar8 & iVar30 == param_7)) {
          pcVar17 = "UNTESTED_BUILD";
          pcVar16 = "Untested firmware build";
        }
      }
      pcVar23 = "verified";
    }
    rp_add(auStack_82c4,"verdict=%s",pcVar17);
    rp_add(auStack_82c4,"verdict_title=%s",pcVar16);
    pcVar16 = "unknown";
    pbVar21 = (byte *)pcVar16;
    if (local_b8[0] != 0) {
      pbVar21 = local_b8;
    }
    rp_add(auStack_82c4,"device_codename=%s",pbVar21);
    puVar15 = (ulong *)pcVar16;
    if ((byte)local_120[0] != '\0') {
      puVar15 = local_120;
    }
    rp_add(auStack_82c4,"device_model=%s",puVar15);
    rp_add(auStack_82c4,"matched_codename=%s",*ppuVar26);
    rp_add(auStack_82c4,"profile_model=%s",ppuVar26[1]);
    rp_add(auStack_82c4,"profile_soc=%s",ppuVar26[2]);
    puVar15 = (ulong *)ppuVar26[4];
    rp_add(auStack_82c4,"profile_kernel=%s",puVar15);
    rp_add(auStack_82c4,"profile_android=%s",ppuVar26[5]);
    rp_add(auStack_82c4,"profile_api=%d",iVar30);
    pcVar17 = "none";
    if (*ppuVar26[7] != '\0') {
      pcVar17 = ppuVar26[7];
    }
    rp_add(auStack_82c4,"profile_incremental=%s",pcVar17);
    if ((byte)local_1a0[0] != '\0') {
      pcVar16 = (char *)local_1a0;
    }
    rp_add(auStack_82c4,"kernel_detected=%s",pcVar16);
    puVar3 = &DAT_00100f07;
    if (uVar24 == 0) {
      puVar3 = &DAT_001011fd;
    }
    rp_add(auStack_82c4,"kernel_series_match=%s",puVar3);
    puVar3 = &DAT_00100f07;
    if (uVar28 == 0) {
      puVar3 = &DAT_001011fd;
    }
    rp_add(auStack_82c4,"kernel_prefix_match=%s",puVar3);
    puVar3 = &DAT_00100f07;
    if (iVar30 != param_7) {
      puVar3 = &DAT_001011fd;
    }
    rp_add(auStack_82c4,"api_match=%s",puVar3);
    puVar3 = &DAT_00100f07;
    if (!bVar8) {
      puVar3 = &DAT_001011fd;
    }
    rp_add(auStack_82c4,"build_tested=%s",puVar3);
    rp_add(auStack_82c4,"reference_status=%s",pcVar23);
    rp_add(auStack_82c4,"confidence=%d",local_8304);
    rp_add(auStack_82c4,"note=%s",ppuVar26[9]);
    uVar18 = 0;
    if (iVar10 != 0) {
      uVar18 = uVar24;
    }
    if (((bVar8) && ((uVar28 & uVar18) != 0)) && (iVar30 == param_7)) {
      rp_add(auStack_82c4,
             "note=Codename, kernel release, API level and build incremental match the documented reference profile."
            );
      pcVar16 = 
      "note=Match reflects published reference research; validate on this headset before relying on it."
      ;
    }
    else if (iVar10 == 0) {
      rp_add(auStack_82c4,
             "note=No validated offset profile exists for this target in the reference research build."
            );
      pcVar16 = 
      "note=Detection and read-only diagnostics only; no kernel-operation compatibility is claimed."
      ;
    }
    else {
      if (uVar24 == 0) {
        pcVar16 = "note=Kernel release does not match the documented %s series for this device.";
      }
      else {
        if (uVar28 != 0) {
          rp_add(auStack_82c4,
                 "note=Device and kernel match the documented profile, but firmware differs from the reference build."
                );
          pcVar16 = 
          "note=Reference tooling refuses unknown builds rather than guessing offsets; no compatibility is claimed."
          ;
          goto LAB_00106c24;
        }
        pcVar16 = "note=Kernel series matches, but the release does not start with documented %s.";
        puVar22 = puVar15;
      }
      rp_add(auStack_82c4,pcVar16,puVar22);
      pcVar16 = "note=No compatibility is claimed for this firmware.";
    }
LAB_00106c24:
    rp_add(auStack_82c4,pcVar16);
    lVar13 = (**(code **)(*param_1 + 0x30))(param_1,"java/lang/String");
    if (lVar13 != 0) {
      lVar13 = (**(code **)(*param_1 + 0x560))(param_1,local_2c4,lVar13,0);
      if ((lVar13 != 0) && (0 < local_2c4)) {
        uVar27 = 0;
        puVar29 = auStack_82c4;
        do {
          lVar14 = (**(code **)(*param_1 + 0x538))(param_1,puVar29);
          if (lVar14 == 0) goto LAB_00106ce4;
          (**(code **)(*param_1 + 0x570))(param_1,lVar13,uVar27 & 0xffffffff,lVar14);
          (**(code **)(*param_1 + 0xb8))(param_1,lVar14);
          uVar27 = uVar27 + 1;
          puVar29 = puVar29 + 0x100;
        } while ((long)uVar27 < (long)local_2c4);
      }
      goto LAB_00106ce8;
    }
  }
LAB_00106ce4:
  lVar13 = 0;
LAB_00106ce8:
  if (*(long *)(lVar7 + 0x28) == local_78) {
    return lVar13;
  }
                    // WARNING: Subroutine does not return
  __stack_chk_fail();
}



undefined8 icontains(char *param_1,char *param_2)

{
  uint uVar1;
  char cVar2;
  byte bVar3;
  byte bVar4;
  size_t sVar5;
  undefined8 uVar6;
  size_t sVar7;
  uint uVar8;
  
  sVar5 = strlen(param_2);
  if (sVar5 == 0) {
LAB_00106dac:
    uVar6 = 1;
  }
  else {
    cVar2 = *param_1;
    while (cVar2 != '\0') {
      sVar7 = 0;
      while( true ) {
        bVar3 = param_1[sVar7];
        if (bVar3 == 0) break;
        bVar4 = param_2[sVar7];
        uVar1 = bVar3 | 0x20;
        if (0x19 < bVar3 - 0x41) {
          uVar1 = (uint)bVar3;
        }
        uVar8 = bVar4 | 0x20;
        if (0x19 < bVar4 - 0x41) {
          uVar8 = (uint)bVar4;
        }
        if (uVar1 != uVar8) break;
        sVar7 = sVar7 + 1;
        if (sVar5 == sVar7) goto LAB_00106dac;
      }
      if (sVar5 == sVar7) goto LAB_00106dac;
      param_1 = param_1 + 1;
      cVar2 = *param_1;
    }
    uVar6 = 0;
  }
  return uVar6;
}



// snprintf(char*, unsigned long pass_object_size1, char const*, ...)

void snprintf(char *param_1,ulong param_2,char *param_3,...)

{
  long lVar1;
  undefined8 in_x4;
  undefined8 in_x5;
  undefined8 in_x6;
  undefined8 in_x7;
  long lVar2;
  undefined8 in_d0;
  undefined8 local_90;
  undefined8 uStack_88;
  undefined8 local_80;
  undefined8 uStack_78;
  undefined1 *local_70;
  undefined1 **ppuStack_68;
  undefined8 *puStack_60;
  undefined8 uStack_58;
  
  puStack_60 = &local_90;
  lVar1 = tpidr_el0;
  lVar2 = *(long *)(lVar1 + 0x28);
  ppuStack_68 = &local_70;
  uStack_58 = 0xffffff80ffffffe0;
  local_90 = in_x4;
  uStack_88 = in_x5;
  local_80 = in_x6;
  uStack_78 = in_x7;
  local_70 = (undefined1 *)register0x00000008;
  __vsnprintf_chk(param_1,param_3,0,param_2,&DAT_00100fa0,&local_70,in_x6,in_x7,in_d0);
  if (*(long *)(lVar1 + 0x28) == lVar2) {
    return;
  }
                    // WARNING: Subroutine does not return
  __stack_chk_fail();
}



void FUN_00106e60(void)

{
  (*(code *)(undefined *)0x0)();
  return;
}



void __cxa_finalize(void)

{
  __cxa_finalize();
  return;
}



void __cxa_atexit(void)

{
  __cxa_atexit();
  return;
}



void __register_atfork(void)

{
  __register_atfork();
  return;
}



void __android_log_print(void)

{
  __android_log_print();
  return;
}



void __stack_chk_fail(void)

{
                    // WARNING: Subroutine does not return
  __stack_chk_fail();
}



// WARNING: Unknown calling convention -- yet parameter storage is locked

int vsnprintf(char *__s,size_t __maxlen,char *__format,__gnuc_va_list __arg)

{
  int iVar1;
  
  iVar1 = vsnprintf(__s,__maxlen,__format,__arg);
  return iVar1;
}



// WARNING: Unknown calling convention -- yet parameter storage is locked

int strcasecmp(char *__s1,char *__s2)

{
  int iVar1;
  
  iVar1 = strcasecmp(__s1,__s2);
  return iVar1;
}



void __strchr_chk(void)

{
  __strchr_chk();
  return;
}



// WARNING: Unknown calling convention -- yet parameter storage is locked

long strtol(char *__nptr,char **__endptr,int __base)

{
  long lVar1;
  
  lVar1 = strtol(__nptr,__endptr,__base);
  return lVar1;
}



// WARNING: Unknown calling convention -- yet parameter storage is locked

char * strchr(char *__s,int __c)

{
  char *pcVar1;
  
  pcVar1 = strchr(__s,__c);
  return pcVar1;
}



// WARNING: Unknown calling convention -- yet parameter storage is locked

size_t strlen(char *__s)

{
  size_t sVar1;
  
  sVar1 = strlen(__s);
  return sVar1;
}



// WARNING: Unknown calling convention -- yet parameter storage is locked

int strncmp(char *__s1,char *__s2,size_t __n)

{
  int iVar1;
  
  iVar1 = strncmp(__s1,__s2,__n);
  return iVar1;
}



// WARNING: Unknown calling convention -- yet parameter storage is locked

int strcmp(char *__s1,char *__s2)

{
  int iVar1;
  
  iVar1 = strcmp(__s1,__s2);
  return iVar1;
}



void __vsnprintf_chk(void)

{
  __vsnprintf_chk();
  return;
}


