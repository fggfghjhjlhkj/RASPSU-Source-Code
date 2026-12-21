typedef unsigned char   undefined;

typedef unsigned char    byte;
typedef unsigned char    dwfenc;
typedef unsigned int    dword;
typedef unsigned long    qword;
typedef unsigned int    uint;
typedef unsigned long    ulong;
typedef unsigned long long    ulonglong;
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

typedef struct utsname utsname, *Putsname;

struct utsname {
    char sysname[65];
    char nodename[65];
    char release[65];
    char version[65];
    char machine[65];
    char domainname[65];
};

typedef long __ssize_t;

typedef __ssize_t ssize_t;

typedef uint __uid_t;

typedef void *__gnuc_va_list;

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



pointer __dso_handle;
undefined __atexit_handler_wrapper;
undefined1 g_ready;
undefined DAT_00100c71;
undefined DAT_00100cc7;
undefined DAT_00100de6;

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
                    // WARNING: Could not recover jumptable at 0x001051e4. Too many branches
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



undefined8 Java_com_raspsu_app_core_CoreNative_nativeAbi(void)

{
  return 0x10000;
}



void Java_com_raspsu_app_core_CoreNative_nativeInit(void)

{
  long lVar1;
  int iVar2;
  long lVar3;
  undefined4 *puVar4;
  undefined8 uVar5;
  utsname uStack_1be;
  long local_38;
  
  lVar1 = tpidr_el0;
  local_38 = *(long *)(lVar1 + 0x28);
  lVar3 = sysconf(0x27);
  if (0 < lVar3) {
    iVar2 = uname(&uStack_1be);
    if (iVar2 == 0) {
      g_ready = 1;
      __android_log_print(4,"RASPSU_Core","init ok abi=0x%x kernel=%s",0x10000,uStack_1be.release);
      uVar5 = 0x10000;
      goto LAB_001052c8;
    }
  }
  puVar4 = (undefined4 *)__errno();
  __android_log_print(6,"RASPSU_Core","init failed: page_size=%ld errno=%d",lVar3,*puVar4);
  uVar5 = 0xffffffff;
  g_ready = 0;
LAB_001052c8:
  if (*(long *)(lVar1 + 0x28) == local_38) {
    return;
  }
                    // WARNING: Subroutine does not return
  __stack_chk_fail(uVar5);
}



void Java_com_raspsu_app_core_CoreNative_nativeStatus(long *param_1)

{
  char *pcVar1;
  
  pcVar1 = "READY";
  if (g_ready == '\0') {
    pcVar1 = "UNINITIALIZED";
  }
                    // WARNING: Could not recover jumptable at 0x00105318. Too many branches
                    // WARNING: Treating indirect jump as call
  (**(code **)(*param_1 + 0x538))(param_1,pcVar1);
  return;
}



void Java_com_raspsu_app_core_CoreNative_nativeGetProperty
               (long *param_1,undefined8 param_2,long param_3)

{
  long lVar1;
  int iVar2;
  char *__s;
  size_t sVar3;
  undefined *puVar4;
  long lVar5;
  undefined1 local_a4 [91];
  undefined1 local_49;
  long local_48;
  
  lVar1 = tpidr_el0;
  local_48 = *(long *)(lVar1 + 0x28);
  lVar5 = *param_1;
  if (param_3 != 0) {
    __s = (char *)(**(code **)(lVar5 + 0x548))(param_1,param_3,0);
    if (__s != (char *)0x0) {
      local_a4[0] = 0;
      sVar3 = strlen(__s);
      if (sVar3 - 1 < 0x1f) {
        iVar2 = __system_property_get(__s,local_a4);
        (**(code **)(*param_1 + 0x550))(param_1,param_3,__s);
        if (iVar2 < 1) goto LAB_00105410;
        puVar4 = local_a4;
        local_49 = 0;
      }
      else {
        (**(code **)(*param_1 + 0x550))(param_1,param_3,__s);
LAB_00105410:
        puVar4 = &DAT_00100c71;
      }
      (**(code **)(*param_1 + 0x538))(param_1,puVar4);
      if (*(long *)(lVar1 + 0x28) == local_48) {
        return;
      }
      goto LAB_00105450;
    }
    lVar5 = *param_1;
  }
  if (*(long *)(lVar1 + 0x28) == local_48) {
                    // WARNING: Could not recover jumptable at 0x001053f4. Too many branches
                    // WARNING: Treating indirect jump as call
    (**(code **)(lVar5 + 0x538))(param_1,&DAT_00100c71);
    return;
  }
LAB_00105450:
                    // WARNING: Subroutine does not return
  __stack_chk_fail();
}



long Java_com_raspsu_app_core_CoreNative_nativeProbe(long *param_1)

{
  undefined *puVar1;
  long lVar2;
  int iVar3;
  undefined4 uVar4;
  __uid_t _Var5;
  long lVar6;
  long lVar7;
  int *piVar8;
  ssize_t sVar9;
  ulong extraout_x1;
  char *pcVar10;
  ulonglong uVar11;
  ulonglong uVar12;
  ulong uVar13;
  undefined1 *puVar14;
  undefined8 local_a358;
  char local_a350 [160];
  char local_a2b0 [4096];
  undefined1 auStack_92b0 [4096];
  char local_82b0 [8];
  undefined8 uStack_82a8;
  undefined8 uStack_82a0;
  undefined8 uStack_8298;
  undefined8 local_8290;
  undefined8 uStack_8288;
  undefined8 uStack_8280;
  undefined8 uStack_8278;
  undefined8 local_8270;
  undefined8 uStack_8268;
  undefined8 uStack_8260;
  undefined8 uStack_8258;
  undefined8 local_8250;
  undefined8 uStack_8248;
  undefined8 uStack_8240;
  undefined8 uStack_8238;
  undefined8 local_8230;
  undefined8 uStack_8228;
  undefined8 uStack_8220;
  undefined8 uStack_8218;
  undefined8 local_8210;
  undefined8 uStack_8208;
  undefined8 local_8200;
  utsname uStack_81f2;
  undefined1 auStack_806c [32768];
  int local_6c;
  long local_68;
  
  lVar2 = tpidr_el0;
  local_68 = *(long *)(lVar2 + 0x28);
  local_6c = 0;
  iVar3 = uname(&uStack_81f2);
  lVar6 = sysconf(0x27);
  lVar7 = sysconf(0x61);
  rp_add(auStack_806c,"module=libraspsu_core");
  rp_add(auStack_806c,"abi=arm64-v8a");
  rp_add(auStack_806c,"pointer_bits=%u",0x40);
  rp_add(auStack_806c,"native_version=%s","1.0.0");
  rp_add(auStack_806c,"native_abi=0x%08x",0x10000);
  if (lVar6 < 1) {
    lVar6 = -1;
  }
  rp_add(auStack_806c,"page_size=%ld",lVar6);
  if (lVar7 < 1) {
    lVar7 = -1;
  }
  rp_add(auStack_806c,"cpu_count=%ld",lVar7);
  uVar4 = android_get_device_api_level();
  rp_add(auStack_806c,"api_level=%d",uVar4);
  if (iVar3 == 0) {
    rp_add(auStack_806c,"uname_sysname=%s",&uStack_81f2);
    rp_add(auStack_806c,"uname_release=%s",uStack_81f2.release);
    rp_add(auStack_806c,"uname_version=%s",uStack_81f2.version);
    rp_add(auStack_806c,"uname_machine=%s",uStack_81f2.machine);
  }
  else {
    rp_add(auStack_806c,"uname_sysname=unavailable");
    rp_add(auStack_806c,"uname_release=unavailable");
    rp_add(auStack_806c,"uname_version=unavailable");
    rp_add(auStack_806c,"uname_machine=unavailable");
  }
  local_8200 = 0;
  uStack_8228 = 0;
  local_8230 = 0;
  uStack_8218 = 0;
  uStack_8220 = 0;
  uStack_8208 = 0;
  local_8210 = 0;
  uStack_8268 = 0;
  local_8270 = 0;
  uStack_8258 = 0;
  uStack_8260 = 0;
  uStack_8248 = 0;
  local_8250 = 0;
  uStack_8238 = 0;
  uStack_8240 = 0;
  uStack_82a8 = 0;
  builtin_strncpy(local_82b0,"unknown",8);
  uStack_8298 = 0;
  uStack_82a0 = 0;
  uStack_8288 = 0;
  local_8290 = 0;
  uStack_8278 = 0;
  uStack_8280 = 0;
  iVar3 = __open_2("/proc/cpuinfo",0x80000);
  if (-1 < iVar3) {
    lVar6 = 0;
    do {
      lVar7 = __read_chk(iVar3,auStack_92b0 + lVar6,0xfff - lVar6,0xffffffffffffffff);
      if (lVar7 < 0) {
        piVar8 = (int *)__errno();
        if (*piVar8 != 4) {
          close(iVar3);
          goto LAB_00105758;
        }
      }
      else {
        lVar6 = lVar7 + lVar6;
        if (lVar7 == 0) break;
      }
    } while (lVar6 + 1U < 0x1000);
    close(iVar3);
    auStack_92b0[lVar6] = 0;
    if (0 < (int)lVar6) {
      pcVar10 = local_a2b0;
      iVar3 = rp_proc_value(auStack_92b0,"Features",pcVar10,0xb8);
      if ((iVar3 == 0) && (local_a2b0[0] != '\0')) {
        snprintf(local_82b0,extraout_x1,pcVar10);
      }
    }
  }
LAB_00105758:
  rp_add(auStack_806c,"cpu_features=%s",local_82b0);
  iVar3 = __open_2("/proc/meminfo",0x80000);
  if (iVar3 < 0) {
LAB_001058c0:
    uVar11 = 0xffffffffffffffff;
    uVar12 = 0xffffffffffffffff;
  }
  else {
    lVar6 = 0;
    do {
      lVar7 = __read_chk(iVar3,local_a2b0 + lVar6,0xfff - lVar6,0xffffffffffffffff);
      if (lVar7 < 0) {
        piVar8 = (int *)__errno();
        if (*piVar8 != 4) {
          close(iVar3);
          goto LAB_001058c0;
        }
      }
      else {
        lVar6 = lVar7 + lVar6;
        if (lVar7 == 0) break;
      }
    } while (lVar6 + 1U < 0x1000);
    close(iVar3);
    local_a2b0[lVar6] = '\0';
    if ((int)lVar6 < 1) goto LAB_001058c0;
    iVar3 = rp_proc_value(local_a2b0,"MemTotal",local_a350,0x30);
    uVar12 = 0xffffffffffffffff;
    if ((iVar3 == 0) && (local_a350[0] != '\0')) {
      local_a358 = (char *)0x0;
      piVar8 = (int *)__errno();
      *piVar8 = 0;
      uVar12 = strtoull(local_a350,(char **)&local_a358,10);
      if (local_a358 == local_a350 || *piVar8 != 0) {
        uVar12 = 0xffffffffffffffff;
      }
    }
    iVar3 = rp_proc_value(local_a2b0,"MemAvailable",local_a350,0x30);
    uVar11 = 0xffffffffffffffff;
    if ((iVar3 == 0) && (local_a350[0] != '\0')) {
      local_a358 = (char *)0x0;
      piVar8 = (int *)__errno();
      *piVar8 = 0;
      uVar11 = strtoull(local_a350,(char **)&local_a358,10);
      if (local_a358 == local_a350 || *piVar8 != 0) {
        uVar11 = 0xffffffffffffffff;
      }
    }
  }
  rp_add(auStack_806c,"mem_total_kb=%lld",uVar12);
  rp_add(auStack_806c,"mem_available_kb=%lld",uVar11);
  iVar3 = __open_2("/sys/fs/selinux/enforce",0x80000);
  if (-1 < iVar3) {
    lVar6 = 0;
    do {
      lVar7 = __read_chk(iVar3,local_a350 + lVar6,0x2f - lVar6,0xffffffffffffffff);
      if (lVar7 < 0) {
        piVar8 = (int *)__errno();
        if (*piVar8 != 4) {
          close(iVar3);
          goto LAB_00105a00;
        }
      }
      else {
        lVar6 = lVar7 + lVar6;
        if (lVar7 == 0) break;
      }
    } while (lVar6 + 1U < 0x30);
    close(iVar3);
    local_a350[lVar6] = '\0';
    if (-1 < (int)lVar6) {
      lVar6 = __strlen_chk(local_a350,0x30);
      while ((lVar6 != 0 &&
             ((byte)local_a350[lVar6 + -1] < 0x21 &&
              (1L << ((ulong)(byte)local_a350[lVar6 + -1] & 0x3f) & 0x100002600U) != 0))) {
        local_a350[lVar6 + -1] = '\0';
        lVar6 = lVar6 + -1;
      }
      if (local_a350[0] != '\0') {
        local_a358 = (char *)0x0;
        piVar8 = (int *)__errno();
        *piVar8 = 0;
        lVar6 = strtol(local_a350,(char **)&local_a358,10);
        if (local_a358 == local_a350 || *piVar8 != 0) {
          lVar6 = -1;
        }
        goto LAB_00105a04;
      }
    }
  }
LAB_00105a00:
  lVar6 = -1;
LAB_00105a04:
  rp_add(auStack_806c,"selinux_enforce=%ld",lVar6);
  _Var5 = getuid();
  rp_add(auStack_806c,"uid=%ld",_Var5);
  _Var5 = geteuid();
  rp_add(auStack_806c,"euid=%ld",_Var5);
  iVar3 = access("/data/local/tmp",2);
  puVar1 = &DAT_00100cc7;
  if (iVar3 != 0) {
    puVar1 = &DAT_00100de6;
  }
  rp_add(auStack_806c,"data_local_tmp_writable=%s",puVar1);
  iVar3 = access("/data/local/tmp/.raspsu",0);
  puVar1 = &DAT_00100cc7;
  if (iVar3 != 0) {
    puVar1 = &DAT_00100de6;
  }
  rp_add(auStack_806c,"staging_dir_present=%s",puVar1);
  sVar9 = readlink("/proc/self/exe",local_a350,0x9f);
  if (sVar9 < 1) {
    rp_add(auStack_806c,"self_exe=unknown");
  }
  else {
    local_a350[sVar9] = '\0';
    rp_add(auStack_806c,"self_exe=%s",local_a350);
  }
  lVar6 = (**(code **)(*param_1 + 0x30))(param_1,"java/lang/String");
  if (lVar6 == 0) {
LAB_00105bc8:
    lVar6 = 0;
  }
  else {
    lVar6 = (**(code **)(*param_1 + 0x560))(param_1,local_6c,lVar6,0);
    if ((lVar6 != 0) && (0 < local_6c)) {
      uVar13 = 0;
      puVar14 = auStack_806c;
      do {
        lVar7 = (**(code **)(*param_1 + 0x538))(param_1,puVar14);
        if (lVar7 == 0) goto LAB_00105bc8;
        (**(code **)(*param_1 + 0x570))(param_1,lVar6,uVar13 & 0xffffffff,lVar7);
        (**(code **)(*param_1 + 0xb8))(param_1,lVar7);
        uVar13 = uVar13 + 1;
        puVar14 = puVar14 + 0x100;
      } while ((long)uVar13 < (long)local_6c);
    }
  }
  if (*(long *)(lVar2 + 0x28) == local_68) {
    return lVar6;
  }
                    // WARNING: Subroutine does not return
  __stack_chk_fail();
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



undefined8 rp_proc_value(char *param_1,char *param_2,void *param_3,ulong param_4)

{
  char cVar1;
  int iVar2;
  size_t sVar3;
  char *pcVar4;
  long lVar5;
  ulong uVar6;
  ulong uVar7;
  byte *pbVar8;
  size_t sVar9;
  long lVar10;
  
  sVar3 = strlen(param_2);
LAB_00105d14:
  if (*param_1 == '\0') {
    return 0xffffffff;
  }
  pcVar4 = strchr(param_1,10);
  if (pcVar4 == (char *)0x0) {
    sVar9 = strlen(param_1);
    lVar10 = sVar9 - sVar3;
    if (sVar3 <= sVar9 && lVar10 != 0) goto LAB_00105d54;
  }
  else {
    sVar9 = (long)pcVar4 - (long)param_1;
    lVar10 = sVar9 - sVar3;
    if (sVar3 <= sVar9 && lVar10 != 0) {
LAB_00105d54:
      iVar2 = strncmp(param_1,param_2,sVar3);
      if (iVar2 == 0) {
        lVar5 = 0;
        uVar6 = sVar3;
        do {
          cVar1 = param_1[uVar6];
          if ((cVar1 != ' ') && (cVar1 != '\t')) {
            if (cVar1 == ':') {
              uVar6 = uVar6 + 1;
            }
            uVar7 = (ulong)(cVar1 == ':');
            if (uVar6 < sVar9) {
              goto LAB_00105dcc;
            }
            break;
          }
          uVar6 = uVar6 + 1;
          lVar5 = lVar5 + 1;
        } while (sVar9 != uVar6);
      }
    }
  }
  goto LAB_00105d0c;
  while (lVar5 = lVar5 + 1, (sVar9 - sVar3) - uVar7 != lVar5) {
LAB_00105dcc:
    if ((param_1[lVar5 + uVar7 + sVar3] != ' ') && (param_1[lVar5 + uVar7 + sVar3] != '\t')) {
      pcVar4 = param_1 + sVar3;
      if (cVar1 == ':') {
        pcVar4 = pcVar4 + 1;
      }
      sVar3 = (lVar10 - (ulong)(cVar1 == ':')) - lVar5;
      if (sVar3 == 0) goto LAB_00105e30;
      pbVar8 = (byte *)(param_1 + sVar9);
      goto LAB_00105e10;
    }
  }
LAB_00105d0c:
  param_1 = pcVar4 + 1;
  if (pcVar4 == (char *)0x0) {
    return 0xffffffff;
  }
  goto LAB_00105d14;
  while (sVar3 = sVar3 - 1, sVar3 != 0) {
LAB_00105e10:
    pbVar8 = pbVar8 + -1;
    if (0x20 < *pbVar8 || (1L << ((ulong)*pbVar8 & 0x3f) & 0x100002200U) == 0) break;
  }
LAB_00105e30:
  if (param_4 <= sVar3) {
    sVar3 = param_4 - 1;
  }
  memcpy(param_3,pcVar4 + lVar5,sVar3);
  *(undefined1 *)((long)param_3 + sVar3) = 0;
  return 0;
}



// snprintf(char*, unsigned long pass_object_size1, char const*, ...)

void snprintf(char *param_1,ulong param_2,char *param_3,...)

{
  long lVar1;
  int iVar2;
  undefined8 in_x4;
  undefined8 in_x5;
  undefined8 in_x6;
  undefined8 in_x7;
  long lVar3;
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
  lVar3 = *(long *)(lVar1 + 0x28);
  ppuStack_68 = &local_70;
  uStack_58 = 0xffffff80ffffffe0;
  local_90 = in_x4;
  uStack_88 = in_x5;
  local_80 = in_x6;
  uStack_78 = in_x7;
  local_70 = (undefined1 *)register0x00000008;
  iVar2 = vsnprintf(param_1,0xb8,"%s",&local_70);
  if (*(long *)(lVar1 + 0x28) == lVar3) {
    return;
  }
                    // WARNING: Subroutine does not return
  __stack_chk_fail(iVar2);
}



void FUN_00105f20(void)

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



// WARNING: Unknown calling convention -- yet parameter storage is locked

long sysconf(int __name)

{
  long lVar1;
  
  lVar1 = sysconf(__name);
  return lVar1;
}



// WARNING: Unknown calling convention -- yet parameter storage is locked

int uname(utsname *__name)

{
  int iVar1;
  
  iVar1 = uname(__name);
  return iVar1;
}



void __errno(void)

{
  __errno();
  return;
}



void __stack_chk_fail(void)

{
                    // WARNING: Subroutine does not return
  __stack_chk_fail();
}



// WARNING: Unknown calling convention -- yet parameter storage is locked

size_t strlen(char *__s)

{
  size_t sVar1;
  
  sVar1 = strlen(__s);
  return sVar1;
}



void __system_property_get(void)

{
  __system_property_get();
  return;
}



void android_get_device_api_level(void)

{
  android_get_device_api_level();
  return;
}



void __open_2(void)

{
  __open_2();
  return;
}



void __read_chk(void)

{
  __read_chk();
  return;
}



// WARNING: Unknown calling convention -- yet parameter storage is locked

int close(int __fd)

{
  int iVar1;
  
  iVar1 = close(__fd);
  return iVar1;
}



// WARNING: Unknown calling convention -- yet parameter storage is locked

ulonglong strtoull(char *__nptr,char **__endptr,int __base)

{
  ulonglong uVar1;
  
  uVar1 = strtoull(__nptr,__endptr,__base);
  return uVar1;
}



void __strlen_chk(void)

{
  __strlen_chk();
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

__uid_t getuid(void)

{
  __uid_t _Var1;
  
  _Var1 = getuid();
  return _Var1;
}



// WARNING: Unknown calling convention -- yet parameter storage is locked

__uid_t geteuid(void)

{
  __uid_t _Var1;
  
  _Var1 = geteuid();
  return _Var1;
}



// WARNING: Unknown calling convention -- yet parameter storage is locked

int access(char *__name,int __type)

{
  int iVar1;
  
  iVar1 = access(__name,__type);
  return iVar1;
}



// WARNING: Unknown calling convention -- yet parameter storage is locked

ssize_t readlink(char *__path,char *__buf,size_t __len)

{
  ssize_t sVar1;
  
  sVar1 = readlink(__path,__buf,__len);
  return sVar1;
}



// WARNING: Unknown calling convention -- yet parameter storage is locked

int vsnprintf(char *__s,size_t __maxlen,char *__format,__gnuc_va_list __arg)

{
  int iVar1;
  
  iVar1 = vsnprintf(__s,__maxlen,__format,__arg);
  return iVar1;
}



// WARNING: Unknown calling convention -- yet parameter storage is locked

char * strchr(char *__s,int __c)

{
  char *pcVar1;
  
  pcVar1 = strchr(__s,__c);
  return pcVar1;
}



// WARNING: Unknown calling convention -- yet parameter storage is locked

int strncmp(char *__s1,char *__s2,size_t __n)

{
  int iVar1;
  
  iVar1 = strncmp(__s1,__s2,__n);
  return iVar1;
}



// WARNING: Unknown calling convention -- yet parameter storage is locked

void * memcpy(void *__dest,void *__src,size_t __n)

{
  void *pvVar1;
  
  pvVar1 = memcpy(__dest,__src,__n);
  return pvVar1;
}


