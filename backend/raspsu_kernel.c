typedef unsigned char   undefined;

typedef unsigned char    byte;
typedef unsigned char    dwfenc;
typedef unsigned int    dword;
typedef unsigned long    qword;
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

typedef struct Elf64_Sym Elf64_Sym, *PElf64_Sym;

struct Elf64_Sym {
    dword st_name;
    byte st_info;
    byte st_other;
    word st_shndx;
    qword st_value;
    qword st_size;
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
undefined DAT_00100ac1;
undefined DAT_00100c3a;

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
                    // WARNING: Could not recover jumptable at 0x00104fbc. Too many branches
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



undefined8 Java_com_raspsu_app_kernel_KernelNative_nativeAbi(void)

{
  return 0x10000;
}



undefined8 Java_com_raspsu_app_kernel_KernelNative_nativeInit(void)

{
  long lVar1;
  int iVar2;
  undefined4 *puVar3;
  undefined8 uVar4;
  utsname uStack_1be;
  long local_38;
  
  lVar1 = tpidr_el0;
  local_38 = *(long *)(lVar1 + 0x28);
  iVar2 = uname(&uStack_1be);
  if (iVar2 == 0) {
    uVar4 = 0x10000;
    __android_log_print(4,"RASPSU_Kernel","init ok abi=0x%x kernel=%s",0x10000,uStack_1be.release);
  }
  else {
    puVar3 = (undefined4 *)__errno();
    __android_log_print(6,"RASPSU_Kernel","init failed: uname errno=%d",*puVar3);
    uVar4 = 0xffffffff;
  }
  if (*(long *)(lVar1 + 0x28) == local_38) {
    return uVar4;
  }
                    // WARNING: Subroutine does not return
  __stack_chk_fail();
}



long Java_com_raspsu_app_kernel_KernelNative_nativeProbe(long *param_1)

{
  char *pcVar1;
  char **ppcVar2;
  char *pcVar3;
  char *pcVar4;
  char *pcVar5;
  char cVar6;
  long lVar7;
  bool bVar8;
  bool bVar9;
  int iVar10;
  int iVar11;
  long lVar12;
  char *pcVar13;
  ssize_t sVar14;
  char *pcVar15;
  int *piVar16;
  undefined *puVar17;
  ulong uVar18;
  ulong uVar19;
  byte *pbVar20;
  undefined8 *puVar21;
  ulong uVar22;
  long lVar23;
  undefined1 *puVar24;
  char *pcVar25;
  int iVar26;
  int iVar27;
  int iVar28;
  int iVar29;
  int iVar30;
  int iVar31;
  int iVar32;
  int iVar34;
  undefined8 uVar33;
  int iVar35;
  int iVar36;
  int iVar37;
  int iVar38;
  int iVar39;
  int iVar40;
  int iVar41;
  int iVar42;
  int iVar43;
  int iVar44;
  int iVar45;
  int iVar46;
  int iVar47;
  int iVar48;
  int iVar49;
  int iVar50;
  int iVar51;
  int iVar52;
  int iVar53;
  int iVar54;
  int iVar55;
  int iVar56;
  undefined8 uVar57;
  undefined8 uVar58;
  undefined8 uVar59;
  char **local_9220;
  utsname uStack_9212;
  undefined1 auStack_908c [32768];
  int local_108c;
  char *local_1088 [3];
  undefined8 local_1070;
  undefined8 auStack_1068 [511];
  long local_70;
  
  lVar7 = tpidr_el0;
  local_70 = *(long *)(lVar7 + 0x28);
  local_108c = 0;
  iVar10 = uname(&uStack_9212);
  pcVar1 = uStack_9212.release;
  pcVar25 = "unavailable";
  if (iVar10 == 0) {
    pcVar13 = (char *)__strchr_chk(pcVar1,0x2e,0x104);
    iVar10 = -1;
    pcVar25 = pcVar1;
    if (pcVar13 == (char *)0x0) goto LAB_00105110;
    iVar11 = -1;
    if (pcVar13 != pcVar1) {
      local_1070 = (char *)0x0;
      lVar23 = strtol(pcVar1,(char **)&local_1070,10);
      if (local_1070 == pcVar13) {
        local_1088[0] = (char *)0x0;
        lVar12 = strtol(pcVar13 + 1,local_1088,10);
        iVar10 = (int)lVar23;
        iVar11 = (int)lVar12;
        if (local_1088[0] == pcVar13 + 1) {
          iVar10 = -1;
          iVar11 = -1;
        }
      }
    }
  }
  else {
LAB_00105110:
    pcVar1 = pcVar25;
    iVar10 = -1;
    iVar11 = -1;
  }
  rp_add(auStack_908c,"module=libraspsu_kernel");
  rp_add(auStack_908c,"native_version=%s","1.0.0");
  rp_add(auStack_908c,"uname_release=%s",pcVar1);
  rp_add(auStack_908c,"kernel_major=%d",iVar10);
  rp_add(auStack_908c,"kernel_minor=%d",iVar11);
  pcVar1 = "unknown";
  if ((iVar10 == 5) && (iVar11 == 10)) {
    pcVar25 = "android12-5.10";
  }
  else if ((iVar10 == 5) && (iVar11 == 0xf)) {
    pcVar25 = "android13-5.15";
  }
  else if ((iVar10 == 6) && (iVar11 == 1)) {
    pcVar25 = "android14-6.1";
  }
  else if ((iVar10 == 6) && (iVar11 == 6)) {
    pcVar25 = "android15-6.6";
  }
  else if ((iVar10 == 6) && (iVar11 == 0xc)) {
    pcVar25 = "android16-6.12";
  }
  else if ((iVar10 == 6) && (iVar11 == 0x12)) {
    pcVar25 = "android17-6.18";
  }
  else {
    pcVar25 = "legacy-4.19";
    if (iVar11 != 0x13 || iVar10 != 4) {
      pcVar25 = pcVar1;
    }
  }
  rp_add(auStack_908c,"kmi=%s",pcVar25);
  local_1070 = (char *)0xffffffffffffffff;
  iVar10 = rp_read_int("/proc/sys/kernel/kptr_restrict",&local_1070);
  pcVar25 = local_1070;
  if (iVar10 != 0) {
    pcVar25 = (char *)0xffffffffffffffff;
  }
  rp_add(auStack_908c,"%s=%ld","kptr_restrict",pcVar25);
  local_1070 = (char *)0xffffffffffffffff;
  iVar10 = rp_read_int("/proc/sys/kernel/dmesg_restrict",&local_1070);
  pcVar25 = local_1070;
  if (iVar10 != 0) {
    pcVar25 = (char *)0xffffffffffffffff;
  }
  rp_add(auStack_908c,"%s=%ld","dmesg_restrict",pcVar25);
  local_1070 = (char *)0xffffffffffffffff;
  iVar10 = rp_read_int("/proc/sys/kernel/perf_event_paranoid",&local_1070);
  pcVar25 = local_1070;
  if (iVar10 != 0) {
    pcVar25 = (char *)0xffffffffffffffff;
  }
  rp_add(auStack_908c,"%s=%ld","perf_event_paranoid",pcVar25);
  local_1070 = (char *)0xffffffffffffffff;
  iVar10 = rp_read_int("/proc/sys/kernel/unprivileged_bpf_disabled",&local_1070);
  pcVar25 = local_1070;
  if (iVar10 != 0) {
    pcVar25 = (char *)0xffffffffffffffff;
  }
  rp_add(auStack_908c,"%s=%ld","unprivileged_bpf_disabled",pcVar25);
  local_1070 = (char *)0xffffffffffffffff;
  iVar10 = rp_read_int("/proc/sys/kernel/randomize_va_space",&local_1070);
  pcVar25 = local_1070;
  if (iVar10 != 0) {
    pcVar25 = (char *)0xffffffffffffffff;
  }
  rp_add(auStack_908c,"%s=%ld","randomize_va_space",pcVar25);
  local_1070 = (char *)0xffffffffffffffff;
  iVar10 = rp_read_int("/proc/sys/vm/mmap_min_addr",&local_1070);
  pcVar25 = local_1070;
  if (iVar10 != 0) {
    pcVar25 = (char *)0xffffffffffffffff;
  }
  rp_add(auStack_908c,"%s=%ld","mmap_min_addr",pcVar25);
  local_1070 = (char *)0xffffffffffffffff;
  iVar10 = rp_read_int("/proc/sys/kernel/yama/ptrace_scope",&local_1070);
  pcVar25 = local_1070;
  if (iVar10 != 0) {
    pcVar25 = (char *)0xffffffffffffffff;
  }
  rp_add(auStack_908c,"%s=%ld","yama_ptrace_scope",pcVar25);
  iVar10 = __open_2("/proc/kallsyms",0x80000);
  if (iVar10 < 0) {
LAB_0010555c:
    iVar10 = 0;
    puVar17 = &DAT_00100c3a;
    bVar8 = true;
    bVar9 = true;
  }
  else {
    lVar23 = 0;
    do {
      lVar12 = __read_chk(iVar10,(long)&local_1070 + lVar23,0x3ff - lVar23,0xffffffffffffffff);
      if (lVar12 < 0) {
        piVar16 = (int *)__errno();
        if (*piVar16 != 4) {
          close(iVar10);
          goto LAB_0010555c;
        }
      }
      else {
        lVar23 = lVar12 + lVar23;
        if (lVar12 == 0) break;
      }
    } while (lVar23 + 1U < 0x400);
    close(iVar10);
    *(undefined1 *)((long)&local_1070 + lVar23) = 0;
    if ((int)lVar23 < 1) goto LAB_0010555c;
    if ((char)local_1070 == '\0') {
      iVar10 = 0;
      bVar9 = true;
    }
    else {
      iVar10 = 0;
      bVar9 = true;
      pcVar25 = (char *)&local_1070;
      do {
        pcVar13 = strchr(pcVar25,10);
        if (pcVar13 == (char *)0x0) break;
        *pcVar13 = '\0';
        if (*pcVar25 != '\0') {
          iVar10 = iVar10 + 1;
          iVar11 = strncmp(pcVar25,"0000000000000000",0x10);
          if (iVar11 != 0) {
            bVar9 = false;
          }
        }
        pcVar25 = pcVar13 + 1;
      } while (*pcVar25 != '\0');
    }
    bVar8 = false;
    puVar17 = &DAT_00100ac1;
  }
  rp_add(auStack_908c,"kallsyms_readable=%s",puVar17);
  rp_add(auStack_908c,"kallsyms_sample_lines=%d",iVar10);
  pcVar25 = "visible";
  if (bVar9) {
    pcVar25 = "masked";
  }
  pcVar13 = pcVar1;
  if (!bVar8) {
    pcVar13 = pcVar25;
  }
  rp_add(auStack_908c,"kallsyms_addresses=%s",pcVar13);
  iVar10 = __open_2("/proc/config.gz",0x80000);
  if (iVar10 < 0) {
    piVar16 = (int *)__errno();
    bVar9 = *piVar16 == 2;
    pcVar25 = "absent";
  }
  else {
    local_1070 = (char *)((ulong)local_1070 & 0xffffffffffff0000);
    sVar14 = read(iVar10,&local_1070,2);
    close(iVar10);
    pcVar25 = "readable_gzip";
    bVar9 = (local_1070._1_1_ == -0x75 && (char)local_1070 == '\x1f') && sVar14 == 2;
  }
  if (!bVar9) {
    pcVar25 = "present_unreadable";
  }
  rp_add(auStack_908c,"config_gz=%s",pcVar25);
  iVar10 = __open_2("/proc/modules",0x80000);
  if (iVar10 < 0) {
LAB_00105700:
    iVar10 = -1;
  }
  else {
    uVar22 = 0;
    do {
      lVar23 = __read_chk(iVar10,(long)&local_1070 + uVar22,0xfff - uVar22,0xffffffffffffffff);
      if (lVar23 < 0) {
        piVar16 = (int *)__errno();
        if (*piVar16 != 4) {
          close(iVar10);
          iVar10 = -1;
          goto LAB_001058bc;
        }
      }
      else {
        uVar22 = lVar23 + uVar22;
        if (lVar23 == 0) break;
      }
    } while (uVar22 + 1 < 0x1000);
    close(iVar10);
    *(undefined1 *)((long)&local_1070 + uVar22) = 0;
    if ((int)uVar22 < 0) goto LAB_00105700;
    if ((int)uVar22 == 0) {
      iVar10 = 0;
    }
    else {
      uVar18 = uVar22 & 0xffffffff;
      if (uVar18 < 8) {
        lVar12 = 0;
        iVar10 = 0;
      }
      else {
        if (uVar18 < 0x20) {
          iVar10 = 0;
          lVar12 = 0;
        }
        else {
          iVar10 = 0;
          iVar11 = 0;
          iVar26 = 0;
          iVar27 = 0;
          uVar19 = uVar22 & 0x1f;
          iVar32 = 0;
          iVar34 = 0;
          iVar35 = 0;
          iVar36 = 0;
          iVar28 = 0;
          iVar29 = 0;
          iVar30 = 0;
          iVar31 = 0;
          iVar37 = 0;
          iVar38 = 0;
          iVar39 = 0;
          iVar40 = 0;
          lVar12 = uVar18 - uVar19;
          iVar41 = 0;
          iVar42 = 0;
          iVar43 = 0;
          iVar44 = 0;
          iVar49 = 0;
          iVar50 = 0;
          iVar51 = 0;
          iVar52 = 0;
          iVar45 = 0;
          iVar46 = 0;
          iVar47 = 0;
          iVar48 = 0;
          iVar53 = 0;
          iVar54 = 0;
          iVar55 = 0;
          iVar56 = 0;
          puVar21 = auStack_1068 + 1;
          lVar23 = lVar12;
          do {
            uVar57 = puVar21[-1];
            uVar33 = puVar21[-2];
            uVar59 = puVar21[1];
            uVar58 = *puVar21;
            lVar23 = lVar23 + -0x20;
            puVar21 = puVar21 + 4;
            iVar37 = iVar37 + (uint)(-((char)((ulong)uVar57 >> 0x20) == '\n') & 1);
            iVar38 = iVar38 + (uint)(-((char)((ulong)uVar57 >> 0x28) == '\n') & 1);
            iVar39 = iVar39 + (uint)(-((char)((ulong)uVar57 >> 0x30) == '\n') & 1);
            iVar40 = iVar40 + (uint)(-((char)((ulong)uVar57 >> 0x38) == '\n') & 1);
            iVar28 = iVar28 + (uint)(-((char)uVar57 == '\n') & 1);
            iVar29 = iVar29 + (uint)(-((char)((ulong)uVar57 >> 8) == '\n') & 1);
            iVar30 = iVar30 + (uint)(-((char)((ulong)uVar57 >> 0x10) == '\n') & 1);
            iVar31 = iVar31 + (uint)(-((char)((ulong)uVar57 >> 0x18) == '\n') & 1);
            iVar10 = iVar10 + (uint)(-((char)uVar33 == '\n') & 1);
            iVar11 = iVar11 + (uint)(-((char)((ulong)uVar33 >> 8) == '\n') & 1);
            iVar26 = iVar26 + (uint)(-((char)((ulong)uVar33 >> 0x10) == '\n') & 1);
            iVar27 = iVar27 + (uint)(-((char)((ulong)uVar33 >> 0x18) == '\n') & 1);
            iVar32 = iVar32 + (uint)(-((char)((ulong)uVar33 >> 0x20) == '\n') & 1);
            iVar34 = iVar34 + (uint)(-((char)((ulong)uVar33 >> 0x28) == '\n') & 1);
            iVar35 = iVar35 + (uint)(-((char)((ulong)uVar33 >> 0x30) == '\n') & 1);
            iVar36 = iVar36 + (uint)(-((char)((ulong)uVar33 >> 0x38) == '\n') & 1);
            iVar53 = iVar53 + (uint)(-((char)((ulong)uVar59 >> 0x20) == '\n') & 1);
            iVar54 = iVar54 + (uint)(-((char)((ulong)uVar59 >> 0x28) == '\n') & 1);
            iVar55 = iVar55 + (uint)(-((char)((ulong)uVar59 >> 0x30) == '\n') & 1);
            iVar56 = iVar56 + (uint)(-((char)((ulong)uVar59 >> 0x38) == '\n') & 1);
            iVar41 = iVar41 + (uint)(-((char)uVar58 == '\n') & 1);
            iVar42 = iVar42 + (uint)(-((char)((ulong)uVar58 >> 8) == '\n') & 1);
            iVar43 = iVar43 + (uint)(-((char)((ulong)uVar58 >> 0x10) == '\n') & 1);
            iVar44 = iVar44 + (uint)(-((char)((ulong)uVar58 >> 0x18) == '\n') & 1);
            iVar45 = iVar45 + (uint)(-((char)uVar59 == '\n') & 1);
            iVar46 = iVar46 + (uint)(-((char)((ulong)uVar59 >> 8) == '\n') & 1);
            iVar47 = iVar47 + (uint)(-((char)((ulong)uVar59 >> 0x10) == '\n') & 1);
            iVar48 = iVar48 + (uint)(-((char)((ulong)uVar59 >> 0x18) == '\n') & 1);
            iVar49 = iVar49 + (uint)(-((char)((ulong)uVar58 >> 0x20) == '\n') & 1);
            iVar50 = iVar50 + (uint)(-((char)((ulong)uVar58 >> 0x28) == '\n') & 1);
            iVar51 = iVar51 + (uint)(-((char)((ulong)uVar58 >> 0x30) == '\n') & 1);
            iVar52 = iVar52 + (uint)(-((char)((ulong)uVar58 >> 0x38) == '\n') & 1);
          } while (lVar23 != 0);
          iVar10 = iVar41 + iVar10 + iVar45 + iVar28 + iVar49 + iVar32 + iVar53 + iVar37 +
                   iVar42 + iVar11 + iVar46 + iVar29 + iVar50 + iVar34 + iVar54 + iVar38 +
                   iVar43 + iVar26 + iVar47 + iVar30 + iVar51 + iVar35 + iVar55 + iVar39 +
                   iVar44 + iVar27 + iVar48 + iVar31 + iVar52 + iVar36 + iVar56 + iVar40;
          if (uVar19 == 0) goto LAB_001058bc;
          if (uVar19 < 8) goto LAB_00105898;
        }
        iVar26 = 0;
        iVar27 = 0;
        iVar28 = 0;
        iVar29 = 0;
        iVar30 = 0;
        iVar31 = 0;
        uVar22 = uVar22 & 7;
        lVar23 = lVar12 + uVar22;
        puVar21 = (undefined8 *)((long)&local_1070 + lVar12);
        lVar12 = uVar18 - uVar22;
        lVar23 = lVar23 - uVar18;
        iVar11 = 0;
        do {
          uVar33 = *puVar21;
          lVar23 = lVar23 + 8;
          iVar28 = iVar28 + (uint)(-((char)((ulong)uVar33 >> 0x20) == '\n') & 1);
          iVar29 = iVar29 + (uint)(-((char)((ulong)uVar33 >> 0x28) == '\n') & 1);
          iVar30 = iVar30 + (uint)(-((char)((ulong)uVar33 >> 0x30) == '\n') & 1);
          iVar31 = iVar31 + (uint)(-((char)((ulong)uVar33 >> 0x38) == '\n') & 1);
          iVar10 = iVar10 + (uint)(-((char)uVar33 == '\n') & 1);
          iVar11 = iVar11 + (uint)(-((char)((ulong)uVar33 >> 8) == '\n') & 1);
          iVar26 = iVar26 + (uint)(-((char)((ulong)uVar33 >> 0x10) == '\n') & 1);
          iVar27 = iVar27 + (uint)(-((char)((ulong)uVar33 >> 0x18) == '\n') & 1);
          puVar21 = puVar21 + 1;
        } while (lVar23 != 0);
        iVar10 = iVar10 + iVar28 + iVar11 + iVar29 + iVar26 + iVar30 + iVar27 + iVar31;
        if (uVar22 == 0) goto LAB_001058bc;
      }
LAB_00105898:
      lVar23 = uVar18 - lVar12;
      pcVar25 = (char *)((long)&local_1070 + lVar12);
      do {
        if (*pcVar25 == '\n') {
          iVar10 = iVar10 + 1;
        }
        lVar23 = lVar23 + -1;
        pcVar25 = pcVar25 + 1;
      } while (lVar23 != 0);
    }
  }
LAB_001058bc:
  pcVar25 = "yes";
  rp_add(auStack_908c,"modules_listed=%d",iVar10);
  iVar10 = __open_2("/proc/self/status",0x80000);
  if (-1 < iVar10) {
    lVar23 = 0;
    do {
      lVar12 = __read_chk(iVar10,(long)&local_1070 + lVar23,0xfff - lVar23,0xffffffffffffffff);
      if (lVar12 < 0) {
        piVar16 = (int *)__errno();
        if (*piVar16 != 4) {
          close(iVar10);
          goto LAB_00105b20;
        }
      }
      else {
        lVar23 = lVar12 + lVar23;
        if (lVar12 == 0) break;
      }
    } while (lVar23 + 1U < 0x1000);
    close(iVar10);
    *(undefined1 *)((long)&local_1070 + lVar23) = 0;
    if (-1 < (int)lVar23) {
      pcVar13 = (char *)&local_1070;
LAB_00105970:
      if (*pcVar13 != '\0') {
        pcVar15 = strchr(pcVar13,10);
        if (pcVar15 == (char *)0x0) {
          uVar22 = strlen(pcVar13);
        }
        else {
          uVar22 = (long)pcVar15 - (long)pcVar13;
        }
        if ((6 < uVar22) && (iVar10 = strncmp(pcVar13,"CapEff",6), iVar10 == 0)) {
          lVar23 = 0;
          uVar18 = 6;
          do {
            cVar6 = pcVar13[uVar18];
            if ((cVar6 != ' ') && (cVar6 != '\t')) {
              if (cVar6 == ':') {
                uVar18 = uVar18 + 1;
              }
              uVar19 = (ulong)(cVar6 == ':');
              if (uVar18 < uVar22) {
                goto LAB_00105a28;
              }
              break;
            }
            uVar18 = uVar18 + 1;
            lVar23 = lVar23 + 1;
          } while (uVar22 != uVar18);
        }
        goto LAB_00105968;
      }
    }
  }
LAB_00105b20:
  uVar22 = 0;
  bVar9 = false;
  pcVar13 = "unavailable:";
LAB_00105b30:
  pcVar15 = "no";
  pcVar3 = pcVar15;
  if ((uVar22 & 0x200000) != 0) {
    pcVar3 = pcVar25;
  }
  if (!bVar9) {
    pcVar3 = pcVar1;
  }
  pcVar4 = pcVar15;
  if ((uVar22 & 0x80000) != 0) {
    pcVar4 = pcVar25;
  }
  if (!bVar9) {
    pcVar4 = pcVar1;
  }
  pcVar5 = pcVar15;
  if ((uVar22 & 0x10000) != 0) {
    pcVar5 = pcVar25;
  }
  if (!bVar9) {
    pcVar5 = pcVar1;
  }
  if ((uVar22 & 2) != 0) {
    pcVar15 = pcVar25;
  }
  if (!bVar9) {
    pcVar15 = pcVar1;
  }
  rp_add(auStack_908c,"cap_effective=%s0x%016llx",pcVar13);
  rp_add(auStack_908c,"cap_dac_override=%s",pcVar15);
  rp_add(auStack_908c,"cap_sys_module=%s",pcVar5);
  rp_add(auStack_908c,"cap_sys_ptrace=%s",pcVar4);
  rp_add(auStack_908c,"cap_sys_admin=%s",pcVar3);
  local_1070 = (char *)0xffffffffffffffff;
  iVar10 = rp_read_int("/sys/fs/selinux/policyvers",&local_1070);
  pcVar1 = local_1070;
  if (iVar10 != 0) {
    pcVar1 = (char *)0xffffffffffffffff;
  }
  rp_add(auStack_908c,"selinux_policyvers=%ld",pcVar1);
  lVar23 = (**(code **)(*param_1 + 0x30))(param_1,"java/lang/String");
  if (lVar23 == 0) {
LAB_00105cc8:
    lVar23 = 0;
  }
  else {
    lVar23 = (**(code **)(*param_1 + 0x560))(param_1,local_108c,lVar23,0);
    if ((lVar23 != 0) && (0 < local_108c)) {
      uVar22 = 0;
      puVar24 = auStack_908c;
      do {
        lVar12 = (**(code **)(*param_1 + 0x538))(param_1,puVar24);
        if (lVar12 == 0) goto LAB_00105cc8;
        (**(code **)(*param_1 + 0x570))(param_1,lVar23,uVar22 & 0xffffffff,lVar12);
        (**(code **)(*param_1 + 0xb8))(param_1,lVar12);
        uVar22 = uVar22 + 1;
        puVar24 = puVar24 + 0x100;
      } while ((long)uVar22 < (long)local_108c);
    }
  }
  if (*(long *)(lVar7 + 0x28) == local_70) {
    return lVar23;
  }
                    // WARNING: Subroutine does not return
  __stack_chk_fail();
  while (lVar23 = lVar23 + 1, (uVar22 - uVar19) + -6 != lVar23) {
LAB_00105a28:
    if ((pcVar13[lVar23 + uVar19 + 6] != ' ') && (pcVar13[lVar23 + uVar19 + 6] != '\t')) {
      pcVar15 = pcVar13;
      if (cVar6 == ':') {
        pcVar15 = pcVar13 + 1;
      }
      uVar18 = ((uVar22 - (cVar6 == ':')) + -6) - lVar23;
      if (uVar18 == 0) goto LAB_00105a90;
      pbVar20 = (byte *)(pcVar13 + uVar22);
      goto LAB_00105a70;
    }
  }
LAB_00105968:
  pcVar13 = pcVar15 + 1;
  if (pcVar15 == (char *)0x0) goto LAB_00105b20;
  goto LAB_00105970;
  while (uVar18 = uVar18 - 1, uVar18 != 0) {
LAB_00105a70:
    pbVar20 = pbVar20 + -1;
    if (0x20 < *pbVar20 || (1L << ((ulong)*pbVar20 & 0x3f) & 0x100002200U) == 0) break;
  }
LAB_00105a90:
  if (0x16 < uVar18) {
    uVar18 = 0x17;
  }
  ppcVar2 = local_1088;
  __memcpy_chk(local_1088,pcVar15 + lVar23 + 6,uVar18,0x18);
  *(undefined1 *)((long)ppcVar2 + uVar18) = 0;
  local_9220 = (char **)0x0;
  piVar16 = (int *)__errno();
  *piVar16 = 0;
  uVar22 = strtoull((char *)local_1088,(char **)&local_9220,0x10);
  bVar9 = *piVar16 == 0 && local_9220 != ppcVar2;
  pcVar13 = "";
  if (*piVar16 != 0 || local_9220 == ppcVar2) {
    uVar22 = 0;
    pcVar13 = "unavailable:";
  }
  goto LAB_00105b30;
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



void rp_read_int(undefined8 param_1,long *param_2)

{
  long lVar1;
  int __fd;
  long lVar2;
  int *piVar3;
  undefined8 uVar4;
  long lVar5;
  undefined8 local_80;
  char local_78 [48];
  long local_48;
  
  lVar1 = tpidr_el0;
  local_48 = *(long *)(lVar1 + 0x28);
  __fd = __open_2(param_1,0x80000);
  if (-1 < __fd) {
    lVar5 = 0;
    do {
      lVar2 = __read_chk(__fd,local_78 + lVar5,0x2f - lVar5,0xffffffffffffffff);
      if (lVar2 < 0) {
        piVar3 = (int *)__errno();
        if (*piVar3 != 4) {
          close(__fd);
          goto LAB_00105f0c;
        }
      }
      else {
        lVar5 = lVar2 + lVar5;
        if (lVar2 == 0) break;
      }
    } while (lVar5 + 1U < 0x30);
    close(__fd);
    local_78[lVar5] = '\0';
    if (-1 < (int)lVar5) {
      lVar5 = __strlen_chk(local_78,0x30);
      while ((lVar5 != 0 &&
             ((byte)local_78[lVar5 + -1] < 0x21 &&
              (1L << ((ulong)(byte)local_78[lVar5 + -1] & 0x3f) & 0x100002600U) != 0))) {
        local_78[lVar5 + -1] = '\0';
        lVar5 = lVar5 + -1;
      }
      if (local_78[0] != '\0') {
        local_80 = (char *)0x0;
        piVar3 = (int *)__errno();
        *piVar3 = 0;
        lVar5 = strtol(local_78,(char **)&local_80,10);
        uVar4 = 0xffffffff;
        if ((*piVar3 == 0) && (local_80 != local_78)) {
          uVar4 = 0;
          *param_2 = lVar5;
        }
        goto LAB_00105f10;
      }
    }
  }
LAB_00105f0c:
  uVar4 = 0xffffffff;
LAB_00105f10:
  if (*(long *)(lVar1 + 0x28) == local_48) {
    return;
  }
                    // WARNING: Subroutine does not return
  __stack_chk_fail(uVar4);
}



void FUN_00105f40(void)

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

ssize_t read(int __fd,void *__buf,size_t __nbytes)

{
  ssize_t sVar1;
  
  sVar1 = read(__fd,__buf,__nbytes);
  return sVar1;
}



// WARNING: Unknown calling convention -- yet parameter storage is locked

size_t strlen(char *__s)

{
  size_t sVar1;
  
  sVar1 = strlen(__s);
  return sVar1;
}



void __memcpy_chk(void)

{
  __memcpy_chk();
  return;
}



// WARNING: Unknown calling convention -- yet parameter storage is locked

ulonglong strtoull(char *__nptr,char **__endptr,int __base)

{
  ulonglong uVar1;
  
  uVar1 = strtoull(__nptr,__endptr,__base);
  return uVar1;
}



// WARNING: Unknown calling convention -- yet parameter storage is locked

int vsnprintf(char *__s,size_t __maxlen,char *__format,__gnuc_va_list __arg)

{
  int iVar1;
  
  iVar1 = vsnprintf(__s,__maxlen,__format,__arg);
  return iVar1;
}



void __strlen_chk(void)

{
  __strlen_chk();
  return;
}


