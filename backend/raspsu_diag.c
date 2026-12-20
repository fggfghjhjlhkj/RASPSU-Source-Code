typedef unsigned char   undefined;

typedef unsigned char    byte;
typedef unsigned char    dwfenc;
typedef unsigned int    dword;
typedef unsigned long    qword;
typedef unsigned int    uint;
typedef unsigned long    ulong;
typedef unsigned char    undefined1;
typedef unsigned short    undefined2;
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

typedef union pthread_mutex_t pthread_mutex_t, *Ppthread_mutex_t;

typedef struct __pthread_mutex_s __pthread_mutex_s, *P__pthread_mutex_s;

typedef struct __pthread_internal_list __pthread_internal_list, *P__pthread_internal_list;

typedef struct __pthread_internal_list __pthread_list_t;

struct __pthread_internal_list {
    struct __pthread_internal_list *__prev;
    struct __pthread_internal_list *__next;
};

struct __pthread_mutex_s {
    int __lock;
    uint __count;
    int __owner;
    uint __nusers;
    int __kind;
    int __spins;
    __pthread_list_t __list;
};

union pthread_mutex_t {
    struct __pthread_mutex_s __data;
    char __size[40];
    long __align;
};

typedef void *__gnuc_va_list;

typedef struct Elf64_Sym Elf64_Sym, *PElf64_Sym;

struct Elf64_Sym {
    dword st_name;
    byte st_info;
    byte st_other;
    word st_shndx;
    qword st_value;
    qword st_size;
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
undefined4 g_head;
undefined8 g_next_seq;
undefined1[27648] g_ring;
undefined1 g_lock;
undefined4 g_count;
undefined1 g_ready;
undefined DAT_00100968;
undefined DAT_0010091e;
undefined DAT_00100988;
undefined DAT_001009f7;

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
                    // WARNING: Could not recover jumptable at 0x00104dfc. Too many branches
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



undefined8 Java_com_raspsu_app_diag_DiagNative_nativeAbi(void)

{
  return 0x10000;
}



undefined8 Java_com_raspsu_app_diag_DiagNative_nativeInit(void)

{
  long lVar1;
  byte bVar2;
  long lVar3;
  uint uVar4;
  int iVar5;
  long lVar6;
  byte bVar7;
  
  pthread_mutex_lock((pthread_mutex_t *)&g_lock);
  g_ready = 1;
  if (g_count == 0) {
    lVar3 = (long)(int)g_head * 0xd8;
    bVar7 = 0x6e;
    lVar6 = g_next_seq + 1;
    *(long *)(g_ring + lVar3) = g_next_seq;
    g_next_seq = lVar6;
    *(undefined4 *)(g_ring + lVar3 + 8) = 1;
    *(undefined4 *)(g_ring + lVar3 + 0xc) = 0x67616964;
    g_ring[lVar3 + 0x10] = 0;
    lVar6 = 0;
    do {
      bVar2 = 0x20;
      if ((0x1f < bVar7 && bVar7 != 0x7f) && bVar7 != 0x7c) {
        bVar2 = bVar7;
      }
      *(byte *)(lVar3 + 0x10de98 + lVar6) = bVar2;
      lVar1 = lVar6 + 1;
      bVar7 = "native ring initialised"[lVar6 + 1];
      lVar6 = lVar1;
    } while (lVar1 != 0x17);
    g_ring[lVar3 + 0x37] = 0;
    uVar4 = -(g_head + 1);
    g_head = g_head + 1 & 0x7f;
    g_count = 1;
    if (-1 < (int)uVar4) {
      g_head = -(uVar4 & 0x7f);
    }
  }
  iVar5 = g_count;
  pthread_mutex_unlock((pthread_mutex_t *)&g_lock);
  __android_log_print(4,"RASPSU_Diag","init ok abi=0x%x entries=%d",0x10000,iVar5);
  return 0x10000;
}



int Java_com_raspsu_app_diag_DiagNative_nativeLog
              (long *param_1,undefined8 param_2,uint param_3,long param_4,long param_5)

{
  byte bVar1;
  byte bVar2;
  long lVar3;
  long lVar4;
  uint uVar5;
  int iVar6;
  long lVar7;
  ulong uVar8;
  ulong uVar9;
  int iVar10;
  byte local_120 [200];
  long local_58;
  
  lVar4 = tpidr_el0;
  local_58 = *(long *)(lVar4 + 0x28);
  local_120[0xbd] = 0;
  local_120[0xbe] = 0;
  local_120[0xbf] = 0;
  local_120[0xc0] = 0;
  local_120[0xc1] = 0;
  local_120[0xc2] = 0;
  local_120[0xc3] = 0;
  local_120[0xb5] = 0;
  local_120[0xb6] = 0;
  local_120[0xb7] = 0;
  local_120[0xb8] = 0;
  local_120[0xb9] = 0;
  local_120[0xba] = 0;
  local_120[0xbb] = 0;
  local_120[0xbc] = 0;
  local_120[0xc4] = 0;
  local_120[0xc5] = 0;
  local_120[0xc6] = 0;
  local_120[199] = 0;
  local_120[0xa9] = 0;
  local_120[0xaa] = 0;
  local_120[0xab] = 0;
  local_120[0xac] = 0;
  local_120[0xad] = 0;
  local_120[0xae] = 0;
  local_120[0xaf] = 0;
  local_120[0xb0] = 0;
  local_120[0xb1] = 0;
  local_120[0xb2] = 0;
  local_120[0xb3] = 0;
  local_120[0xa1] = 0;
  local_120[0xa2] = 0;
  local_120[0xa3] = 0;
  local_120[0xa4] = 0;
  local_120[0xa5] = 0;
  local_120[0xa6] = 0;
  local_120[0xa7] = 0;
  local_120[0xa8] = 0;
  local_120[0x99] = 0;
  local_120[0x9a] = 0;
  local_120[0x9b] = 0;
  local_120[0x9c] = 0;
  local_120[0x9d] = 0;
  local_120[0x9e] = 0;
  local_120[0x9f] = 0;
  local_120[0xa0] = 0;
  local_120[0x91] = 0;
  local_120[0x92] = 0;
  local_120[0x93] = 0;
  local_120[0x94] = 0;
  local_120[0x95] = 0;
  local_120[0x96] = 0;
  local_120[0x97] = 0;
  local_120[0x98] = 0;
  local_120[0x89] = 0;
  local_120[0x8a] = 0;
  local_120[0x8b] = 0;
  local_120[0x8c] = 0;
  local_120[0x8d] = 0;
  local_120[0x8e] = 0;
  local_120[0x8f] = 0;
  local_120[0x90] = 0;
  local_120[0x81] = 0;
  local_120[0x82] = 0;
  local_120[0x83] = 0;
  local_120[0x84] = 0;
  local_120[0x85] = 0;
  local_120[0x86] = 0;
  local_120[0x87] = 0;
  local_120[0x88] = 0;
  local_120[0x79] = 0;
  local_120[0x7a] = 0;
  local_120[0x7b] = 0;
  local_120[0x7c] = 0;
  local_120[0x7d] = 0;
  local_120[0x7e] = 0;
  local_120[0x7f] = 0;
  local_120[0x80] = 0;
  local_120[0x71] = 0;
  local_120[0x72] = 0;
  local_120[0x73] = 0;
  local_120[0x74] = 0;
  local_120[0x75] = 0;
  local_120[0x76] = 0;
  local_120[0x77] = 0;
  local_120[0x78] = 0;
  local_120[0x69] = 0;
  local_120[0x6a] = 0;
  local_120[0x6b] = 0;
  local_120[0x6c] = 0;
  local_120[0x6d] = 0;
  local_120[0x6e] = 0;
  local_120[0x6f] = 0;
  local_120[0x70] = 0;
  local_120[0x61] = 0;
  local_120[0x62] = 0;
  local_120[99] = 0;
  local_120[100] = 0;
  local_120[0x65] = 0;
  local_120[0x66] = 0;
  local_120[0x67] = 0;
  local_120[0x68] = 0;
  local_120[0x59] = 0;
  local_120[0x5a] = 0;
  local_120[0x5b] = 0;
  local_120[0x5c] = 0;
  local_120[0x5d] = 0;
  local_120[0x5e] = 0;
  local_120[0x5f] = 0;
  local_120[0x60] = 0;
  local_120[0x51] = 0;
  local_120[0x52] = 0;
  local_120[0x53] = 0;
  local_120[0x54] = 0;
  local_120[0x55] = 0;
  local_120[0x56] = 0;
  local_120[0x57] = 0;
  local_120[0x58] = 0;
  local_120[0x49] = 0;
  local_120[0x4a] = 0;
  local_120[0x4b] = 0;
  local_120[0x4c] = 0;
  local_120[0x4d] = 0;
  local_120[0x4e] = 0;
  local_120[0x4f] = 0;
  local_120[0x50] = 0;
  local_120[0x41] = 0;
  local_120[0x42] = 0;
  local_120[0x43] = 0;
  local_120[0x44] = 0;
  local_120[0x45] = 0;
  local_120[0x46] = 0;
  local_120[0x47] = 0;
  local_120[0x48] = 0;
  local_120[0x39] = 0;
  local_120[0x3a] = 0;
  local_120[0x3b] = 0;
  local_120[0x3c] = 0;
  local_120[0x3d] = 0;
  local_120[0x3e] = 0;
  local_120[0x3f] = 0;
  local_120[0x40] = 0;
  local_120[0x31] = 0;
  local_120[0x32] = 0;
  local_120[0x33] = 0;
  local_120[0x34] = 0;
  local_120[0x35] = 0;
  local_120[0x36] = 0;
  local_120[0x37] = 0;
  local_120[0x38] = 0;
  local_120[0x29] = 0;
  local_120[0x2a] = 0;
  local_120[0x2b] = 0;
  local_120[0x2c] = 0;
  local_120[0x2d] = 0;
  local_120[0x2e] = 0;
  local_120[0x2f] = 0;
  local_120[0x30] = 0;
  local_120[0x21] = 0;
  local_120[0x22] = 0;
  local_120[0x23] = 0;
  local_120[0x24] = 0;
  local_120[0x25] = 0;
  local_120[0x26] = 0;
  local_120[0x27] = 0;
  local_120[0x28] = 0;
  local_120[0x19] = 0;
  local_120[0x1a] = 0;
  local_120[0x1b] = 0;
  local_120[0x1c] = 0;
  local_120[0x1d] = 0;
  local_120[0x1e] = 0;
  local_120[0x1f] = 0;
  local_120[0x20] = 0;
  local_120[0x11] = 0;
  local_120[0x12] = 0;
  local_120[0x13] = 0;
  local_120[0x14] = 0;
  local_120[0x15] = 0;
  local_120[0x16] = 0;
  local_120[0x17] = 0;
  local_120[0x18] = 0;
  local_120[9] = 0;
  local_120[10] = 0;
  local_120[0xb] = 0;
  local_120[0xc] = 0;
  local_120[0xd] = 0;
  local_120[0xe] = 0;
  local_120[0xf] = 0;
  local_120[0x10] = 0;
  local_120[1] = 0;
  local_120[2] = 0;
  local_120[3] = 0;
  local_120[4] = 0;
  local_120[5] = 0;
  local_120[6] = 0;
  local_120[7] = 0;
  local_120[8] = 0;
  local_120[0xb4] = 0;
  if ((param_4 != 0) && (lVar7 = (**(code **)(*param_1 + 0x548))(param_1,param_4,0), lVar7 != 0)) {
    snprintf((char *)(local_120 + 0xb4),0x14,(char *)0x14,&DAT_00100968,lVar7);
    (**(code **)(*param_1 + 0x550))(param_1,param_4,lVar7);
  }
  local_120[0] = 0;
  if ((param_5 != 0) && (lVar7 = (**(code **)(*param_1 + 0x548))(param_1,param_5,0), lVar7 != 0)) {
    snprintf((char *)local_120,0xb4,(char *)0xb4,&DAT_00100968,lVar7);
    (**(code **)(*param_1 + 0x550))(param_1,param_5,lVar7);
  }
  pthread_mutex_lock((pthread_mutex_t *)&g_lock);
  lVar7 = g_next_seq;
  if (g_ready == '\x01') {
    param_3 = param_3 & ((int)param_3 >> 0x1f ^ 0xffffffffU);
    lVar3 = (long)(int)g_head * 0xd8;
    g_next_seq = g_next_seq + 1;
    if (3 < param_3) {
      param_3 = 4;
    }
    *(uint *)(g_ring + lVar3 + 8) = param_3;
    *(long *)(g_ring + lVar3) = lVar7;
    if (local_120[0xb4] == 0) {
      uVar8 = 0;
    }
    else {
      uVar9 = 0;
      bVar2 = local_120[0xb4];
      do {
        uVar8 = uVar9 + 1;
        bVar1 = 0x20;
        if ((0x1f < bVar2 && bVar2 != 0x7f) && bVar2 != 0x7c) {
          bVar1 = bVar2;
        }
        *(byte *)(lVar3 + 0x10de84 + uVar9) = bVar1;
      } while ((uVar8 < 0x13) &&
              (bVar2 = *(byte *)(((ulong)(local_120 + 0xb4) | 1) + uVar9), uVar9 = uVar8, bVar2 != 0
              ));
    }
    *(undefined1 *)(lVar3 + 0x10de84 + uVar8) = 0;
    lVar7 = (long)(int)g_head * 0xd8 + 0x10de98;
    if (local_120[0] == 0) {
      uVar8 = 0;
    }
    else {
      uVar9 = 0;
      bVar2 = local_120[0];
      do {
        uVar8 = uVar9 + 1;
        bVar1 = 0x20;
        if ((0x1f < bVar2 && bVar2 != 0x7f) && bVar2 != 0x7c) {
          bVar1 = bVar2;
        }
        *(byte *)(lVar7 + uVar9) = bVar1;
      } while ((uVar8 < 0xb3) &&
              (bVar2 = *(byte *)(((ulong)local_120 | 1) + uVar9), uVar9 = uVar8, bVar2 != 0));
    }
    *(undefined1 *)(lVar7 + uVar8) = 0;
    uVar5 = -(g_head + 1);
    g_head = g_head + 1 & 0x7f;
    if (-1 < (int)uVar5) {
      g_head = -(uVar5 & 0x7f);
    }
    iVar10 = g_count;
    if (g_count < 0x80) {
      iVar10 = g_count + 1;
      g_count = iVar10;
    }
  }
  else {
    iVar10 = -1;
  }
  iVar6 = pthread_mutex_unlock((pthread_mutex_t *)&g_lock);
  if (*(long *)(lVar4 + 0x28) == local_58) {
    return iVar10;
  }
                    // WARNING: Subroutine does not return
  __stack_chk_fail(iVar6);
}



undefined4 Java_com_raspsu_app_diag_DiagNative_nativeCount(void)

{
  undefined4 uVar1;
  
  pthread_mutex_lock((pthread_mutex_t *)&g_lock);
  uVar1 = g_count;
  pthread_mutex_unlock((pthread_mutex_t *)&g_lock);
  return uVar1;
}



long Java_com_raspsu_app_diag_DiagNative_nativeDump(long *param_1)

{
  bool bVar1;
  uint uVar2;
  uint uVar3;
  long lVar4;
  uint uVar5;
  long lVar6;
  long lVar7;
  int iVar8;
  ulong uVar9;
  char *pcVar10;
  int iVar11;
  char acStack_8074 [32768];
  int local_74;
  long local_70;
  
  lVar4 = tpidr_el0;
  local_70 = *(long *)(lVar4 + 0x28);
  local_74 = 0;
  pthread_mutex_lock((pthread_mutex_t *)&g_lock);
  uVar2 = (g_head - g_count) + 0x80;
  uVar3 = -uVar2;
  uVar2 = uVar2 & 0x7f;
  if (-1 < (int)uVar3) {
    uVar2 = -(uVar3 & 0x7f);
  }
  iVar8 = local_74;
  if (0 < g_count) {
    iVar8 = 0;
    iVar11 = 1;
    do {
      uVar3 = (uVar2 + iVar11) - 1;
      uVar5 = -uVar3;
      uVar3 = uVar3 & 0x7f;
      if (-1 < (int)uVar5) {
        uVar3 = -(uVar5 & 0x7f);
      }
      lVar6 = (long)(int)uVar3 * 0xd8;
      snprintf(acStack_8074 + (long)iVar8 * 0x100,0xffffffffffffffff,(char *)0x100,"%llu|%d|%s|%s",
               *(undefined8 *)(g_ring + lVar6),(ulong)*(uint *)(g_ring + lVar6 + 8),lVar6 + 0x10de84
               ,lVar6 + 0x10de98);
      iVar8 = local_74 + 1;
    } while ((iVar11 < g_count) &&
            (iVar11 = iVar11 + 1, bVar1 = local_74 < 0x7f, local_74 = iVar8, bVar1));
  }
  local_74 = iVar8;
  pthread_mutex_unlock((pthread_mutex_t *)&g_lock);
  lVar6 = (**(code **)(*param_1 + 0x30))(param_1,"java/lang/String");
  if (lVar6 == 0) {
LAB_00105428:
    lVar6 = 0;
  }
  else {
    lVar6 = (**(code **)(*param_1 + 0x560))(param_1,local_74,lVar6,0);
    if ((lVar6 != 0) && (0 < local_74)) {
      uVar9 = 0;
      pcVar10 = acStack_8074;
      do {
        lVar7 = (**(code **)(*param_1 + 0x538))(param_1,pcVar10);
        if (lVar7 == 0) goto LAB_00105428;
        (**(code **)(*param_1 + 0x570))(param_1,lVar6,uVar9 & 0xffffffff,lVar7);
        (**(code **)(*param_1 + 0xb8))(param_1,lVar7);
        uVar9 = uVar9 + 1;
        pcVar10 = pcVar10 + 0x100;
      } while ((long)uVar9 < (long)local_74);
    }
  }
  if (*(long *)(lVar4 + 0x28) != local_70) {
                    // WARNING: Subroutine does not return
    __stack_chk_fail();
  }
  return lVar6;
}



undefined4 Java_com_raspsu_app_diag_DiagNative_nativeChecksum(void)

{
  int iVar1;
  undefined4 uVar2;
  
  iVar1 = pthread_mutex_lock((pthread_mutex_t *)&g_lock);
  uVar2 = checksum_locked(iVar1);
  pthread_mutex_unlock((pthread_mutex_t *)&g_lock);
  return uVar2;
}



uint checksum_locked(void)

{
  uint uVar1;
  uint uVar2;
  long lVar3;
  uint uVar4;
  byte *pbVar5;
  long lVar6;
  uint uVar7;
  int iVar8;
  byte abStack_170 [256];
  long local_70;
  
  lVar3 = tpidr_el0;
  local_70 = *(long *)(lVar3 + 0x28);
  uVar7 = 0x811c9dc5;
  uVar1 = (g_head - g_count) + 0x80;
  uVar2 = -uVar1;
  uVar1 = uVar1 & 0x7f;
  if (-1 < (int)uVar2) {
    uVar1 = -(uVar2 & 0x7f);
  }
  if (0 < g_count) {
    iVar8 = 0;
    do {
      uVar4 = -(iVar8 + uVar1);
      uVar2 = iVar8 + uVar1 & 0x7f;
      if (-1 < (int)uVar4) {
        uVar2 = -(uVar4 & 0x7f);
      }
      lVar6 = (long)(int)uVar2 * 0xd8;
      snprintf((char *)abStack_170,0x100,(char *)0x100,"%llu|%d|%s|%s",
               *(undefined8 *)(g_ring + lVar6),(ulong)*(uint *)(g_ring + lVar6 + 8),lVar6 + 0x10de84
               ,lVar6 + 0x10de98);
      lVar6 = __strlen_chk(abStack_170,0x100);
      pbVar5 = abStack_170;
      for (; lVar6 != 0; lVar6 = lVar6 + -1) {
        uVar7 = (uVar7 ^ *pbVar5) * 0x1000193;
        pbVar5 = pbVar5 + 1;
      }
      iVar8 = iVar8 + 1;
      uVar7 = (uVar7 ^ 10) * 0x1000193;
    } while (iVar8 < g_count);
  }
  if (*(long *)(lVar3 + 0x28) == local_70) {
    return uVar7;
  }
                    // WARNING: Subroutine does not return
  __stack_chk_fail();
}



undefined8 Java_com_raspsu_app_diag_DiagNative_nativeClear(void)

{
  pthread_mutex_lock((pthread_mutex_t *)&g_lock);
  g_head = 0;
  g_count = 0;
  pthread_mutex_unlock((pthread_mutex_t *)&g_lock);
  return 0;
}



long Java_com_raspsu_app_diag_DiagNative_nativeSelfTest(long *param_1)

{
  uint uVar1;
  undefined *puVar2;
  char *pcVar3;
  uint uVar4;
  long lVar5;
  uint uVar6;
  byte bVar7;
  int iVar8;
  bool bVar9;
  bool bVar10;
  int iVar11;
  undefined4 uVar12;
  long lVar13;
  long lVar14;
  byte *pbVar15;
  uint uVar16;
  ulong uVar17;
  undefined1 *puVar18;
  undefined8 uVar19;
  undefined8 uVar20;
  undefined1 auStack_824c [32768];
  int local_24c;
  undefined7 local_248;
  undefined1 uStack_241;
  undefined7 uStack_240;
  undefined8 local_148;
  undefined4 local_140;
  undefined4 local_13c;
  undefined1 local_138;
  undefined4 local_128;
  undefined2 local_124;
  long local_70;
  
  lVar5 = tpidr_el0;
  local_70 = *(long *)(lVar5 + 0x28);
  local_148 = 1;
  local_140 = 1;
  local_13c = 0x65726f63;
  local_138 = 0;
  uVar16 = 0x811c9dc5;
  local_128 = 0x64616572;
  local_124 = 0x79;
  snprintf((char *)&local_248,0x100,(char *)0x100,"%llu|%d|%s|%s",1,1,&local_13c,&local_128);
  bVar9 = CONCAT17(uStack_241,local_248) == 0x65726f637c317c31;
  bVar10 = CONCAT71(uStack_240,uStack_241) == 0x79646165727c65;
  lVar13 = __strlen_chk(&local_248,0x100);
  if (lVar13 != 0) {
    pbVar15 = (byte *)&local_248;
    do {
      lVar13 = lVar13 + -1;
      uVar16 = (uVar16 ^ *pbVar15) * 0x1000193;
      pbVar15 = pbVar15 + 1;
    } while (lVar13 != 0);
  }
  local_24c = 0;
  iVar11 = pthread_mutex_lock((pthread_mutex_t *)&g_lock);
  iVar8 = g_count;
  bVar7 = g_ready;
  if (g_count < 1) {
    uVar20 = 0;
    uVar19 = 0;
  }
  else {
    uVar1 = (g_head - g_count) + 0x80;
    uVar4 = -uVar1;
    uVar1 = uVar1 & 0x7f;
    if (-1 < (int)uVar4) {
      uVar1 = -(uVar4 & 0x7f);
    }
    uVar4 = (g_count + uVar1) - 1;
    uVar6 = -uVar4;
    uVar4 = uVar4 & 0x7f;
    if (-1 < (int)uVar6) {
      uVar4 = -(uVar6 & 0x7f);
    }
    uVar20 = *(undefined8 *)(g_ring + (long)(int)uVar1 * 0xd8);
    uVar19 = *(undefined8 *)(g_ring + (long)(int)uVar4 * 0xd8);
  }
  uVar12 = checksum_locked(iVar11);
  pthread_mutex_unlock((pthread_mutex_t *)&g_lock);
  pcVar3 = "ok";
  if ((!bVar9 || !bVar10) || uVar16 != 0xc2ebd2dd) {
    pcVar3 = "mismatch";
  }
  puVar2 = &DAT_00100988;
  if ((((bVar9 && bVar10) && uVar16 == 0xc2ebd2dd) & bVar7) == 0) {
    puVar2 = &DAT_0010091e;
  }
  rp_add(auStack_824c,"selftest=%s",puVar2);
  rp_add(auStack_824c,"vector_fnv1a_empty=0x%08x (%s)",0x811c9dc5,&DAT_001009f7);
  rp_add(auStack_824c,"vector_fnv1a_raspsu=0x%08x (%s)",0x32bc237b,&DAT_001009f7);
  rp_add(auStack_824c,"vector_format=0x%08x (%s)",uVar16,pcVar3);
  rp_add(auStack_824c,"ring_capacity=%d",0x80);
  rp_add(auStack_824c,"ring_used=%d",iVar8);
  rp_add(auStack_824c,"ring_oldest_seq=%llu",uVar20);
  rp_add(auStack_824c,"ring_newest_seq=%llu",uVar19);
  pcVar3 = "READY";
  if (bVar7 == 0) {
    pcVar3 = "UNINITIALIZED";
  }
  rp_add(auStack_824c,"state=%s",pcVar3);
  rp_add(auStack_824c,"checksum=0x%08x",uVar12);
  lVar13 = (**(code **)(*param_1 + 0x30))(param_1,"java/lang/String");
  if (lVar13 == 0) {
LAB_001059d0:
    lVar13 = 0;
  }
  else {
    lVar13 = (**(code **)(*param_1 + 0x560))(param_1,local_24c,lVar13,0);
    if ((lVar13 != 0) && (0 < local_24c)) {
      uVar17 = 0;
      puVar18 = auStack_824c;
      do {
        lVar14 = (**(code **)(*param_1 + 0x538))(param_1,puVar18);
        if (lVar14 == 0) goto LAB_001059d0;
        (**(code **)(*param_1 + 0x570))(param_1,lVar13,uVar17 & 0xffffffff,lVar14);
        (**(code **)(*param_1 + 0xb8))(param_1,lVar14);
        uVar17 = uVar17 + 1;
        puVar18 = puVar18 + 0x100;
      } while ((long)uVar17 < (long)local_24c);
    }
  }
  if (*(long *)(lVar5 + 0x28) == local_70) {
    return lVar13;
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



// snprintf(char*, unsigned long pass_object_size1, char const*, ...)

void snprintf(char *param_1,ulong param_2,char *param_3,...)

{
  long lVar1;
  undefined8 in_x3;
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
  __vsnprintf_chk(param_1,param_3,0,param_2,in_x3,&local_70,in_x6,in_x7,in_d0);
  if (*(long *)(lVar1 + 0x28) == lVar2) {
    return;
  }
                    // WARNING: Subroutine does not return
  __stack_chk_fail();
}



void FUN_00105b80(void)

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

int pthread_mutex_lock(pthread_mutex_t *__mutex)

{
  int iVar1;
  
  iVar1 = pthread_mutex_lock(__mutex);
  return iVar1;
}



// WARNING: Unknown calling convention -- yet parameter storage is locked

int pthread_mutex_unlock(pthread_mutex_t *__mutex)

{
  int iVar1;
  
  iVar1 = pthread_mutex_unlock(__mutex);
  return iVar1;
}



void __stack_chk_fail(void)

{
                    // WARNING: Subroutine does not return
  __stack_chk_fail();
}



void __strlen_chk(void)

{
  __strlen_chk();
  return;
}



// WARNING: Unknown calling convention -- yet parameter storage is locked

int vsnprintf(char *__s,size_t __maxlen,char *__format,__gnuc_va_list __arg)

{
  int iVar1;
  
  iVar1 = vsnprintf(__s,__maxlen,__format,__arg);
  return iVar1;
}



void __vsnprintf_chk(void)

{
  __vsnprintf_chk();
  return;
}


